package nl.ou.refactoring.advice.uml.structure;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCode;
import nl.ou.refactoring.advice.nodes.code.GraphNodePackage;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeAttribute;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDanger;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDangerDoubleDefinition;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDangerMissingDefinition;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDangerMissingInheritedDefinition;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddClass;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddField;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddMethod;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveClass;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveField;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveMethod;
import nl.ou.refactoring.advice.resources.ResourceProvider;

/**
 * A Unified Modelling Language (UML) Class Diagram.
 */
public final class UMLClassDiagram {
	/**
	 * The type of Unified Modelling Language (UML) Class Diagram.
	 */
	public enum DiagramType {
		AFTER_REFACTORING, BEFORE_REFACTORING,
	}

	private static final Logger LOGGER = LogManager.getLogger(UMLClassDiagram.class);

	private static void addDangerNote(
			final Graph graph,
			final UMLClassDiagram diagram,
			final GraphNodeDanger dangerNode) {
		LOGGER.trace("Adding danger note for danger '{}'", dangerNode.getClass().getName());
		final var noteElements = new ArrayList<UMLClassDiagramElement<?>>();

		addDangerNoteElements(diagram, dangerNode, noteElements);
		if (noteElements.size() == 0) {
			LOGGER.debug(
					"Danger note for danger node '{}' is not relevant for this diagram",
					dangerNode.getClass().getName());
			return;
		}

		// Create and add the note.
		final var noteElementsArray = noteElements.toArray(new UMLClassDiagramElement[] {});
		final var noteMessageTemplate = ResourceProvider.UML.getDangerNoteMessageTemplate(dangerNode.getClass());
		final var noteText =
				MessageFormat.format(
						noteMessageTemplate,
						String.join(
								", ",
								List.of(noteElementsArray)
										.stream()
										.map((noteElement) -> noteElement.toString())
										.collect(Collectors.toUnmodifiableList())));
		final var note = new UMLNote(diagram, noteText, noteElementsArray);
		diagram.notes.add(note);
	}

	private static void addDangerNoteElements(
			final UMLClassDiagram diagram,
			final GraphNodeDanger dangerNode,
			final ArrayList<UMLClassDiagramElement<?>> noteElements) {
		// Note should refer to the culprit that causes the double definition.
		final var microstepNode = dangerNode.getCause().get();
		switch (dangerNode) {
			case GraphNodeDangerDoubleDefinition _: {
				if (diagram.diagramType != UMLClassDiagram.DiagramType.AFTER_REFACTORING) {
					LOGGER.debug(
							"Danger notes concerning double elements are only shown in the 'After' UML Class Diagram, this is not an 'After' diagram");
					break;
				}
				switch (microstepNode) {
					case GraphNodeMicrostepAddClass addClass: {
						LOGGER.trace("A doubly defined class is added");
						final var classNodeAdded = addClass.getClassNode(); // TODO optional?
						final var classElement = diagram.match(classNodeAdded).get();
						noteElements.add(classElement);
						break;
					}
					case GraphNodeMicrostepAddField addField: {
						LOGGER.trace("A doubly defined field is added");
						final var attributeNodeAdded = addField.getAttributeNode().get();
						final var attributeElement = diagram.match(attributeNodeAdded).get();
						noteElements.add(attributeElement);
						break;
					}
					case GraphNodeMicrostepAddMethod addMethod: {
						LOGGER.trace("A doubly defined method is added");
						final var operationNodeAdded = addMethod.getOperationNode().get();
						final var operationElement = diagram.match(operationNodeAdded).get();
						noteElements.add(operationElement);
						break;
					}
					default: {
						LOGGER.warn("Unsupported microstep node '{}'", microstepNode.getClass().getName());
						break;
					}
				}
				break;
			}
			case GraphNodeDangerMissingDefinition _:
			case GraphNodeDangerMissingInheritedDefinition _: {
				if (diagram.diagramType != UMLClassDiagram.DiagramType.BEFORE_REFACTORING) {
					LOGGER.debug(
							"Danger notes concerning missing elements are only shown in the 'Before' UML Class Diagram, this is not a 'Before' diagram");
					break;
				}
				switch (microstepNode) {
					case GraphNodeMicrostepRemoveClass removeClass: {
						LOGGER.trace("A missing class is removed");
						final var classNodeAdded = removeClass.getClassNode(); // TODO optional?
						final var classElement = diagram.match(classNodeAdded).get();
						noteElements.add(classElement);
						break;
					}
					case GraphNodeMicrostepRemoveField removeField: {
						LOGGER.trace("A missing field is removed");
						final var attributeNodeRemoved = removeField.getAttributeNode().get();
						final var attributeElement = diagram.match(attributeNodeRemoved).get();
						noteElements.add(attributeElement);
						break;
					}
					case GraphNodeMicrostepRemoveMethod removeMethod: {
						LOGGER.trace("A missing method is removed");
						final var operationNodeRemoved = removeMethod.getOperationNode(); // TODO optional?
						final var operationElement = diagram.match(operationNodeRemoved).get();
						noteElements.add(operationElement);
						break;
					}
					default: {
						LOGGER.warn("Unsupported microstep node '{}'", microstepNode.getClass().getName());
						break;
					}
				}
				break;
			}
			default: {
				LOGGER.warn("Unsupported danger node '{}'", dangerNode.getClass().getName());
				break;
			}
		}

	}

	private static void addDangerNotes(final Graph graph, final UMLClassDiagram diagram) {
		final var dangerNodes = graph.getNodes(GraphNodeDanger.class);
		for (final var dangerNode : dangerNodes) {
			addDangerNote(graph, diagram, dangerNode);
		}
	}

	/**
	 * Translates the Refactoring Advice Graph {@link Graph} to a Unified Modelling
	 * Language (UML) Class Diagram {@link UMLClassDiagram}.
	 * 
	 * @param graph       The Refactoring Advice Graph (RAG) {@link Graph}.
	 * @param diagramName The name of the UML Class Diagram. Cannot be null, an
	 *                    empty string or a string that contains only white spaces.
	 * @param diagramType The type of UML Class Diagram to construct. Cannot be
	 *                    null.
	 * @return The translated Unified Modelling Language (UML) Class Diagram
	 *         {@link UMLClassDiagram}.
	 * @throws ArgumentNullException Thrown if graph is null.
	 */
	public static UMLClassDiagram fromGraph(final Graph graph, final String diagramName, final DiagramType diagramType)
			throws ArgumentNullException {
		ArgumentGuard.requireNotNull(graph, "graph");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(diagramName, "diagramName");
		ArgumentGuard.requireNotNull(diagramType, "diagramType");
		LOGGER.info(
				"Constructing a UML Class Diagram from Refactoring Advice Graph '{}' with diagram type '{}'",
				graph.getRefactoringName(),
				diagramType.toString());
		final var diagram = new UMLClassDiagram(graph, diagramName, diagramType);
		final var topLevelPackageNodes =
				graph.getNodes(GraphNodePackage.class)
						.stream()
						.filter((node) -> node.getParent().isEmpty())
						.collect(Collectors.toUnmodifiableSet());
		LOGGER.trace(
				"Found {} top level packages in Refactoring Advice Graph '{}'",
				topLevelPackageNodes.size(),
				graph.getRefactoringName());
		for (final var topLevelPackageNode : topLevelPackageNodes) {
			visit(diagram, topLevelPackageNode);
		}

		addDangerNotes(graph, diagram);

		return diagram;
	}

	private static UMLAttribute visit(final UMLClassDiagram diagram, final GraphNodeAttribute attributeNode) {
		final var attributeName = attributeNode.getAttributeName();

		LOGGER.trace("Visiting attribute node '{}'", attributeName);
		final var umlAttribute = new UMLAttribute(diagram, attributeNode);
		diagram.elements.add(umlAttribute);
		return umlAttribute;
	}

	private static UMLClass visit(final UMLClassDiagram diagram, final GraphNodeClass classNode) {
		final var className = classNode.getClassName();
		LOGGER.trace("Visiting class '{}'", className);

		// Attributes
		final var attributeElements = new ArrayList<UMLAttribute>();
		final var attributeNodes = classNode.getAttributeNodes();
		LOGGER.trace("Found {} attributes in class '{}'", attributeNodes.size(), className);
		for (final var attributeNode : attributeNodes) {
			if (diagram.diagramType.equals(DiagramType.BEFORE_REFACTORING)) {
				if (attributeNode.getAddedBy().isPresent()) {
					// Skip if refactoring add this attribute and the "Before" diagram is being
					// constructed.
					continue;
				}
			} else if (diagram.diagramType.equals(DiagramType.AFTER_REFACTORING)) {
				if (attributeNode.getRemovedBy().isPresent()) {
					// Skip if refactoring removes this attribute and the "After" diagram is being
					// constructed.
					continue;
				}
			}
			final var umlAttribute = visit(diagram, attributeNode);
			attributeElements.add(umlAttribute);
		}

		// Operations
		final var operationElements = new ArrayList<UMLOperation>();
		final var operationNodes = classNode.getOperationNodes();
		LOGGER.trace("Found {} operations in class '{}'", operationNodes.size(), className);
		for (final var operationNode : operationNodes) {
			if (diagram.diagramType.equals(DiagramType.BEFORE_REFACTORING) && operationNode.getAddedBy().isPresent()
					|| diagram.diagramType.equals(DiagramType.AFTER_REFACTORING)
							&& operationNode.getRemovedBy().isPresent()) {
				// Skip if refactoring adds this operation and the "Before" diagram is being
				// constructed, or if refactoring removes this operation and the "After" diagram
				// is being constructed.
				continue;
			}
			final var umlOperation = visit(diagram, operationNode);
			operationElements.add(umlOperation);
		}

		final var umlClass = new UMLClass(diagram, classNode, attributeElements, operationElements);
		diagram.elements.add(umlClass);
		return umlClass;
	}

	private static UMLOperation visit(final UMLClassDiagram diagram, final GraphNodeOperation operationNode) {
		// Name
		final var operationName = operationNode.getOperationName();
		LOGGER.trace("Visiting operation '{}'", operationName);

		// Parameters
		final var operationParameterElements = new ArrayList<UMLOperationParameter>();
		final var operationParameterNodes = operationNode.getOperationParameters();
		LOGGER.trace("Found {} operation parameters for operation '{}'", operationParameterNodes.size(), operationName);
		for (final var operationParameterNode : operationParameterNodes) {
			final var operationParameterName = operationParameterNode.getParameterName();
			final var operationParameterTypeName = operationParameterNode.getParameterType().getTypeName();
			final var operationParameterElement =
					new UMLOperationParameter(operationParameterName, operationParameterTypeName);
			operationParameterElements.add(operationParameterElement);
		}

		// Return Type
		final var operationReturnType =
				operationNode.getReturnType().map((typeNode) -> typeNode.getTypeName()).orElse("");
		LOGGER.trace("Determined return type '{}' for operation '{}'", operationReturnType, operationName);

		final var umlOperation = new UMLOperation(diagram, operationNode);
		diagram.elements.add(umlOperation);
		return umlOperation;
	}

	private static UMLPackage visit(final UMLClassDiagram diagram, final GraphNodePackage packageNode) {
		final var packageName = packageNode.getPackageName();
		LOGGER.trace("Visiting package '{}'", packageName);

		final var classElements = new ArrayList<UMLClass>();
		final var classNodes = packageNode.getClassNodes();
		LOGGER.trace("Found {} classes in package '{}'", classNodes.size(), packageName);
		for (final var classNode : classNodes) {
			// TODO skip if before refactoring and class is added or if after refactoring
			// and class is removed (requires implementing the microsteps)
			final var umlClass = visit(diagram, classNode);
			classElements.add(umlClass);
		}

		final var packageElements = new ArrayList<UMLPackage>();
		final var packageNodes = packageNode.getPackageNodes();
		LOGGER.trace("Found {} packages in package '{}'", packageNodes.size(), packageName);
		for (final var packageNodeChild : packageNodes) {
			// TODO skip if before refactoring and package is added or if after refactoring
			// and package is removed (requires implementing the microsteps)
			final var umlPackage = visit(diagram, packageNodeChild);
			packageElements.add(umlPackage);
		}

		final var umlPackage = new UMLPackage(diagram, packageNode);
		diagram.elements.add(umlPackage);
		return umlPackage;
	}

	private final String diagramName;

	private final DiagramType diagramType;
	final Set<UMLClassDiagramElement<? extends GraphNodeCode>> elements;
	private final Graph graph;
	private final Set<UMLNote> notes;

	private UMLClassDiagram(final Graph graph, final String diagramName, final DiagramType diagramType) {
		this.graph = graph;
		this.diagramName = diagramName;
		this.diagramType = diagramType;
		this.elements = new HashSet<>();
		this.notes = new HashSet<>();
	}

	/**
	 * Gets the name of the diagram.
	 * 
	 * @return The name of the diagram.
	 */
	public String getDiagramName() {
		return this.diagramName;
	}

	/**
	 * Gets the diagram type (e.g. before refactoring or after refactoring).
	 * 
	 * @return The {@link DiagramType}.
	 */
	public DiagramType getDiagramType() {
		return this.diagramType;
	}

	/**
	 * Gets an unmodifiable set of elements in the Unified Modelling Language (UML)
	 * Class Diagram.
	 * 
	 * @return Unmodifiable {@link Set} with {@link UMLClassDiagramElement} items.
	 */
	public Set<UMLClassDiagramElement<? extends GraphNodeCode>> getElements() {
		return Collections.unmodifiableSet(this.elements);
	}

	/**
	 * Gets the Refactoring Advice Graph (RAG) on which the Unified Modelling
	 * Language (UML) class diagram is based.
	 * 
	 * @return The Refactoring Advice Graph (RAG) {@link Graph} on which the Unified
	 *         Modelling Language (UML) class diagram is based.
	 */
	public Graph getGraph() {
		return this.graph;
	}

	/**
	 * Gets the {@link UMLNote} elements in the Unified Modelling Language (UML)
	 * Class Diagram.
	 * 
	 * @return An unmodifiable {@link Set} with {@link UMLNote} items.
	 */
	public Set<UMLNote> getNotes() {
		return Collections.unmodifiableSet(this.notes);
	}

	/**
	 * Gets the {@link UMLPackage} elements in the Unified Modelling Language (UML)
	 * Class Diagram.
	 * 
	 * @return An unmodifiable {@link Set} with {@link UMLPackage} items.
	 */
	public Set<UMLPackage> getPackages() {
		return this.elements.stream()
				.filter(UMLPackage.class::isInstance)
				.map(UMLPackage.class::cast)
				.collect(Collectors.toUnmodifiableSet());
	}

	/**
	 * Attempts to match a {@link GraphNodeAttribute} attribute node from a
	 * Refactoring Advice Graph (RAG) {@link Graph} to a Unified Modelling Language
	 * (UML) attribute element in this diagram.
	 * 
	 * @param attributeNode The {@link GraphNodeAttribute} attribute node to match
	 *                      with.
	 * @return An empty {@link Optional} if no match was found, otherwise the
	 *         {@link Optional} contains the matching {@link UMLAttribute}.
	 * @throws ArgumentNullException Thrown if attributeNode is null.
	 */
	public Optional<UMLAttribute> match(final GraphNodeAttribute attributeNode) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(attributeNode, "attributeNode");
		return this.match(attributeNode, UMLAttribute.class);
	}

	/**
	 * Attempts to match a {@link GraphNodeClass} class node from a Refactoring
	 * Advice Graph (RAG) {@link Graph} to a Unified Modelling Language (UML) class
	 * in this diagram.
	 * 
	 * @param classNode The {@link GraphNodeClass} class node to match with.
	 * @return An empty {@link Optional} if no match was found, otherwise the
	 *         {@link Optional} contains the matching {@link UMLClass}.
	 * @throws ArgumentNullException Thrown if classNode is null.
	 */
	public Optional<UMLClass> match(final GraphNodeClass classNode) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(classNode, "classNode");
		return this.match(classNode, UMLClass.class);
	}

	/**
	 * Attempts to match a {@link GraphNodeOperation} operation node from a
	 * Refactoring Advice Graph (RAG) {@link Graph} to a Unified Modelling Language
	 * (UML) operation element in this diagram.
	 * 
	 * @param operationNode The {@link GraphNodeOperation} operation node to match
	 *                      with.
	 * @return An empty {@link Optional} if no match was found, otherwise the
	 *         {@link Optional} contains the matching {@link UMLOperation}.
	 * @throws ArgumentNullException Thrown if operationNode is null.
	 */
	public Optional<UMLOperation> match(final GraphNodeOperation operationNode) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(operationNode, "operationNode");
		return this.match(operationNode, UMLOperation.class);
	}

	/**
	 * Attempts to match a {@link GraphNodePackage} package node from a Refactoring
	 * Advice Graph (RAG) {@link Graph} to a Unified Modelling Language (UML)
	 * package element in this diagram.
	 * 
	 * @param packageNode The {@link GraphNodePackage} package node to match with.
	 * @return An empty {@link Optional} if no match was found, otherwise the
	 *         {@link Optional} contains the matching {@link UMLPackage}.
	 * @throws ArgumentNullException Thrown if packageNode is null.
	 */
	public Optional<UMLPackage> match(final GraphNodePackage packageNode) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(packageNode, "packageNode");
		return this.match(packageNode, UMLPackage.class);
	}

	/**
	 * Attempts to match a code context node from a Refactoring Advice Graph (RAG)
	 * {@link Graph} to a Unified Modelling Language (UML) element in this diagram.
	 * 
	 * @param codeNode The code context node to match a Unified Modelling Language
	 *                 (UML) element with.
	 * @return An {@link Optional} that is empty if no Unified Modelling Language
	 *         (UML) element currently matches, otherwise the {@link Optional}
	 *         contains the matching {@link UMLClassDiagramElement}.
	 */
	private <T extends UMLClassDiagramElement<U>, U extends GraphNodeCode> Optional<T> match(
			final U codeNode,
			Class<T> codeNodeClass) {
		ArgumentGuard.requireNotNull(codeNode, "codeNode");
		return this.elements.stream()
				.filter((element) -> element.getCodeNode() == codeNode)
				.map(codeNodeClass::cast)
				.findAny();
	}
}
