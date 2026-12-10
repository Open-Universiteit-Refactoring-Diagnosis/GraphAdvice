package nl.ou.refactoring.advice.uml.structure;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCodeAccessModifier;
import nl.ou.refactoring.advice.nodes.code.GraphNodePackage;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeAttribute;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;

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

	private final record VisitArguments(DiagramType diagramType) {
		VisitArguments {
			if (diagramType == null) {
				LOGGER.debug("Diagram type is null, defaulting to 'Before Refactoring'");
				diagramType = DiagramType.BEFORE_REFACTORING;
			}
		}
	}

	private static final Logger LOGGER = LogManager.getLogger(UMLClassDiagram.class);

	/**
	 * Translates the Refactoring Advice Graph {@link Graph} to a Unified Modelling
	 * Language (UML) Class Diagram {@link UMLClassDiagram}.
	 * 
	 * @param graph       The Refactoring Advice Graph {@link Graph}.
	 * @param diagramType The type of UML Class Diagram to construct. If null,
	 *                    defaults to {@link DiagramType.BEFORE_REFACTORING}.
	 * @return The translated Unified Modelling Language (UML) Class Diagram
	 *         {@link UMLClassDiagram}.
	 * @throws ArgumentNullException Thrown if graph is null.
	 */
	public static UMLClassDiagram fromGraph(final Graph graph, DiagramType diagramType) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(graph, "graph");
		if (diagramType == null) {
			diagramType = DiagramType.BEFORE_REFACTORING;
		}
		LOGGER.info(
				"Constructing a UML Class Diagram from Refactoring Advice Graph '{}' with diagram type '{}'",
				graph.getRefactoringName(),
				diagramType.toString());
		final var diagram = new UMLClassDiagram(diagramType);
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
			visit(diagram, new VisitArguments(diagramType), topLevelPackageNode);
		}
		return diagram;
	}

	private static UMLAttribute visit(
			UMLClassDiagram diagram,
			VisitArguments visitArguments,
			GraphNodeAttribute attributeNode) {
		final var attributeName = attributeNode.getAttributeName();
		final var attributeTypeNode = attributeNode.getType();
		final var attributeTypeName = attributeTypeNode.map((node) -> node.getTypeName()).orElse("");
		final var attributeVisibility = switch (attributeNode.getAccessModifier()) {
			case GraphNodeCodeAccessModifier.PRIVATE -> UMLVisibility.PUBLIC;
			case GraphNodeCodeAccessModifier.PROTECTED -> UMLVisibility.PROTECTED;
			case GraphNodeCodeAccessModifier.PACKAGE -> UMLVisibility.PACKAGE;
			case GraphNodeCodeAccessModifier.PUBLIC -> UMLVisibility.PUBLIC;
			default -> UMLVisibility.PACKAGE; // default in Java.
		};

		LOGGER.trace("Visiting attribute node '{}'", attributeName);
		final var umlAttribute = new UMLAttribute(attributeName, attributeTypeName, attributeVisibility);
		diagram.elements.add(umlAttribute);
		return umlAttribute;
	}

	private static UMLClass visit(UMLClassDiagram diagram, VisitArguments visitArguments, GraphNodeClass classNode) {
		final var className = classNode.getClassName();
		LOGGER.trace("Visiting class '{}'", className);

		// Attributes
		final var attributeElements = new ArrayList<UMLAttribute>();
		final var attributeNodes = classNode.getAttributeNodes();
		LOGGER.trace("Found {} attributes in class '{}'", attributeNodes.size(), className);
		for (final var attributeNode : attributeNodes) {
			if (visitArguments.diagramType == DiagramType.BEFORE_REFACTORING && attributeNode.getAddedBy().isPresent()
					|| visitArguments.diagramType == DiagramType.AFTER_REFACTORING
							&& attributeNode.getRemovedBy().isPresent()) {
				// Skip if refactoring adds this attribute and the "Before" diagram is being
				// constructed, or if refactoring removes this attribute and the "After" diagram
				// is being constructed.
				continue;
			}
			final var umlAttribute = visit(diagram, visitArguments, attributeNode);
			attributeElements.add(umlAttribute);
		}

		// Operations
		final var operationElements = new ArrayList<UMLOperation>();
		final var operationNodes = classNode.getOperationNodes();
		LOGGER.trace("Found {} operations in class '{}'", operationNodes.size(), className);
		for (final var operationNode : operationNodes) {
			if (visitArguments.diagramType == DiagramType.BEFORE_REFACTORING && operationNode.getAddedBy().isPresent()
					|| visitArguments.diagramType == DiagramType.AFTER_REFACTORING
							&& operationNode.getRemovedBy().isPresent()) {
				// Skip if refactoring adds this operation and the "Before" diagram is being
				// constructed, or if refactoring removes this operation and the "After" diagram
				// is being constructed.
				continue;
			}
			final var umlOperation = visit(diagram, visitArguments, operationNode);
			operationElements.add(umlOperation);
		}

		final var umlClass = new UMLClass(diagram, className, attributeElements, operationElements);
		diagram.elements.add(umlClass);
		return umlClass;
	}

	private static UMLOperation visit(
			UMLClassDiagram diagram,
			VisitArguments visitArguments,
			GraphNodeOperation operationNode) {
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

		final var umlOperation = new UMLOperation(operationName, operationParameterElements, operationReturnType);
		diagram.elements.add(umlOperation);
		return umlOperation;
	}

	private static UMLPackage visit(
			UMLClassDiagram diagram,
			VisitArguments visitArguments,
			GraphNodePackage packageNode) {
		final var packageName = packageNode.getPackageName();
		LOGGER.trace("Visiting package '{}'", packageName);

		final var classElements = new ArrayList<UMLClass>();
		final var classNodes = packageNode.getClassNodes();
		LOGGER.trace("Found {} classes in package '{}'", classNodes.size(), packageName);
		for (final var classNode : classNodes) {
			// TODO skip if before refactoring and class is added or if after refactoring
			// and class is removed (requires implementing the microsteps)
			final var umlClass = visit(diagram, visitArguments, classNode);
			classElements.add(umlClass);
		}

		final var packageElements = new ArrayList<UMLPackage>();
		final var packageNodes = packageNode.getPackageNodes();
		LOGGER.trace("Found {} packages in package '{}'", packageNodes.size(), packageName);
		for (final var packageNodeChild : packageNodes) {
			// TODO skip if before refactoring and package is added or if after refactoring
			// and package is removed (requires implementing the microsteps)
			final var umlPackage = visit(diagram, visitArguments, packageNodeChild);
			packageElements.add(umlPackage);
		}

		final var umlPackage = new UMLPackage(diagram, packageNode.getPackageName(), packageElements, classElements);
		diagram.elements.add(umlPackage);
		return umlPackage;
	}

	private final DiagramType diagramType;

	private final Set<UMLClassDiagramElement> elements;

	private UMLClassDiagram(DiagramType diagramType) {
		this.diagramType = diagramType;
		this.elements = new HashSet<>();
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
	public Set<UMLClassDiagramElement> getElements() {
		return Collections.unmodifiableSet(this.elements);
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
}
