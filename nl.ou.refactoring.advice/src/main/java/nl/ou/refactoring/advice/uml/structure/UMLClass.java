package nl.ou.refactoring.advice.uml.structure;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import nl.ou.refactoring.advice.SortOrder;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;
import nl.ou.refactoring.advice.uml.structure.UMLClassDiagram.DiagramType;

/**
 * A Unified Modelling Language (UML) class.
 */
public final class UMLClass extends UMLClassDiagramElement<GraphNodeClass> {
	private static Collection<UMLAttribute> extractAttributes(
			final UMLClassDiagram diagram,
			final GraphNodeClass classNode) {
		if (classNode == null) {
			return List.of();
		}
		return classNode.getAttributeNodes()
				.stream()
				.filter(
						(attributeNode) -> diagram.getDiagramType().equals(DiagramType.BEFORE_REFACTORING)
								&& attributeNode.getAddedBy().isEmpty()
								|| diagram.getDiagramType().equals(DiagramType.AFTER_REFACTORING)
										&& attributeNode.getRemovedBy().isEmpty())
				.map((attributeNode) -> diagram.match(attributeNode).orElseGet(() -> {
					final var attributeUml = new UMLAttribute(diagram, attributeNode);
					diagram.elements.add(attributeUml);
					return attributeUml;
				}))
				.collect(Collectors.toUnmodifiableList());
	}

	private static Collection<UMLOperation> extractOperations(
			final UMLClassDiagram diagram,
			final GraphNodeClass classNode) {
		if (classNode == null) {
			return List.of();
		}
		return classNode.getOperationNodes()
				.stream()
				.filter(
						(operationNode) -> diagram.getDiagramType().equals(DiagramType.BEFORE_REFACTORING)
								&& operationNode.getAddedBy().isEmpty()
								|| diagram.getDiagramType().equals(DiagramType.AFTER_REFACTORING)
										&& operationNode.getRemovedBy().isEmpty())
				.map((operationNode) -> diagram.match(operationNode).orElseGet(() -> {
					final var operationUml = new UMLOperation(diagram, operationNode);
					diagram.elements.add(operationUml);
					return operationUml;
				}))
				.collect(Collectors.toUnmodifiableList());
	}

	private static UMLComposition mapComposition(
			final UMLClassDiagram diagram,
			final UMLClass currentClass,
			final GraphNodeClass innerClassNode) {
		return diagram.match(innerClassNode)
				.map((innerClassUml) -> new UMLComposition(currentClass, innerClassUml))
				.orElseGet(() -> {
					final var innerClassUml = new UMLClass(diagram, innerClassNode);
					diagram.elements.add(innerClassUml);
					return new UMLComposition(currentClass, innerClassUml);
				});
	}

	private final List<UMLAttribute> attributes;
	private final Set<UMLComposition> compositions;
	private final Optional<UMLInheritance> generalisation;
	private final List<UMLOperation> operations;

	/**
	 * Initialises a new instance of {@link UMLClass}.
	 * 
	 * @param diagram   The Unified Modelling Language (UML) class diagram that owns
	 *                  this UML class. Cannot be null.
	 * @param classNode The class node from the Refactoring Advice Graph (RAG) that
	 *                  represents the class. Cannot be null.
	 * @throws ArgumentNullException Thrown if diagram or classNode is null.
	 */
	public UMLClass(final UMLClassDiagram diagram, final GraphNodeClass classNode) throws ArgumentNullException {
		this(diagram, classNode, extractAttributes(diagram, classNode), extractOperations(diagram, classNode));
	}

	/**
	 * Initialises a new instance of {@link UMLClass}.
	 * 
	 * @param diagram     The UML Class Diagram that owns this UML class. Cannot be
	 *                    null.
	 * @param classNode   The class node from the Refactoring Advice Graph (RAG).
	 *                    Cannot be null.
	 * @param attributes  The UML class attributes. If null, defaults to an empty
	 *                    list. Does not validate against the Refactoring Advice
	 *                    Graph (RAG) to allow showing or hiding certain attributes.
	 * @param operations  The UML class operations. If null, defaults to an empty
	 *                    list. Does not validate against the Refactoring Advice
	 *                    Graph (RAG) to allow showing or hiding certain operations.
	 * @param diagramType The type of Unified Modelling Language (UML) class
	 *                    diagram. Cannot be null.
	 * @throws ArgumentNullException Thrown if diagram or classNode is null.
	 */
	public UMLClass(
			final UMLClassDiagram diagram,
			final GraphNodeClass classNode,
			Collection<UMLAttribute> attributes,
			Collection<UMLOperation> operations) throws ArgumentNullException {
		super(diagram, classNode);
		if (attributes == null) {
			attributes = Collections.unmodifiableList(List.of());
		} else if (attributes instanceof List<UMLAttribute>) {
			attributes = Collections.unmodifiableList((List<UMLAttribute>) attributes);
		} else {
			attributes = attributes.stream().collect(Collectors.toUnmodifiableList());
		}
		this.attributes = (List<UMLAttribute>) attributes;
		if (operations == null) {
			operations = Collections.unmodifiableList(List.of());
		} else if (operations instanceof List<UMLOperation>) {
			operations = Collections.unmodifiableList((List<UMLOperation>) operations);
		} else {
			operations = operations.stream().collect(Collectors.toUnmodifiableList());
		}
		this.operations = (List<UMLOperation>) operations;
		this.generalisation =
				classNode.getGeneralisationClassNode()
						.map(diagram::match)
						.map((match) -> match.map((matchedClass) -> new UMLInheritance(matchedClass, this)))
						.orElse(Optional.empty());
		this.compositions =
				classNode.getInnerClassNodes()
						.stream()
						.map((innerClassNode) -> mapComposition(diagram, this, innerClassNode))
						.collect(Collectors.toUnmodifiableSet());
	}

	/**
	 * Gets the attributes of the class in an unmodifiable list.
	 * 
	 * @return An unmodifiable list of the attributes of the class.
	 */
	public List<UMLAttribute> getAttributes() {
		return Collections.unmodifiableList(this.attributes);
	}

	/**
	 * Gets the attributes of the class in an unmodifiable list and in sorted order.
	 * 
	 * @param sortOrder The sort order of the returned list.
	 * @return An unmodifiable list of the attributes of the class, in sorted order.
	 * @exception ArgumentNullException Thrown if sortOrder is null.
	 */
	public List<UMLAttribute> getAttributes(final SortOrder sortOrder) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(sortOrder, "sortOrder");

		final var comparator = new Comparator<UMLAttribute>() {
			@Override
			public int compare(UMLAttribute o1, UMLAttribute o2) {
				return o1.getName().compareTo(o2.getName());
			}
		};

		return this.attributes.stream().sorted(comparator).collect(Collectors.toUnmodifiableList());
	}

	/**
	 * Gets the compositions of the class.
	 * 
	 * @return The compositions of the class.
	 */
	public Set<UMLComposition> getCompositions() {
		return this.compositions;
	}

	/**
	 * Gets the generalisation {@link UMLClass}.
	 * 
	 * @return An {@link Optional} that is empty if this class has no
	 *         generalisation, otherwise the {@link Optional} contains the
	 *         generalising {@link UMLClass}.
	 */
	public Optional<UMLInheritance> getGeneralisation() {
		return this.generalisation;
	}

	@Override
	public String getName() {
		return this.codeNode.getClassName();
	}

	@Override
	public String getNameFull() {
		final var stringBuilder = new StringBuilder();
		this.codeNode.getPackageNode().ifPresent((packageNode) -> {
			stringBuilder.append(packageNode.getPackageNameFull() + "::");
		});
		stringBuilder.append(this.codeNode.getClassName());
		return stringBuilder.toString();
	}

	/**
	 * Gets the operations of the class in an unmodifiable list.
	 * 
	 * @return An unmodifiable list of the operations of the class.
	 */
	public List<UMLOperation> getOperations() {
		return this.operations;
	}

	/**
	 * Gets the operations of the class in an unmodifiable list and in sorted order.
	 * 
	 * @param sortOrder The sort order of the returned list.
	 * @return An unmodifiable list of the operations of the class, in sorted order.
	 * @throws ArgumentNullException Thrown if sortOrder is null.
	 */
	public List<UMLOperation> getOperations(final SortOrder sortOrder) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(sortOrder, "sortOrder");

		final var comparator = new Comparator<UMLOperation>() {
			@Override
			public int compare(UMLOperation o1, UMLOperation o2) {
				return o1.getName().compareTo(o2.getName());
			}
		};

		return this.operations.stream().sorted(comparator).collect(Collectors.toUnmodifiableList());
	}
}
