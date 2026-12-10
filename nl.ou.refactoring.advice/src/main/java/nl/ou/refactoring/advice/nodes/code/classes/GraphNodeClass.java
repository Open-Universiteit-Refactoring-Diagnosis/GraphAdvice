package nl.ou.refactoring.advice.nodes.code.classes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.SortOrder;
import nl.ou.refactoring.advice.contracts.ArgumentEmptyException;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.edges.code.GraphEdgeHas;
import nl.ou.refactoring.advice.edges.code.GraphEdgeIs;
import nl.ou.refactoring.advice.nodes.GraphNode;
import nl.ou.refactoring.advice.nodes.GraphNodeBase;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCode;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCodeAccessModifier;
import nl.ou.refactoring.advice.nodes.code.GraphNodeInterface;
import nl.ou.refactoring.advice.nodes.code.GraphNodePackage;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperationParameter;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperationParameterSignature;
import nl.ou.refactoring.advice.nodes.code.tokens.GraphNodeIdentifier;
import nl.ou.refactoring.advice.validation.code.classes.GraphNodeClassHasMultipleGeneralisationsException;

/**
 * A node in a Refactoring Advice Graph that represents a Class.
 */
public final class GraphNodeClass extends GraphNodeCode {
	private static final Collection<Enum<?>> ACCESS_MODIFIERS_PERMITTED =
			Set.of(new Enum<?>[] { GraphNodeCodeAccessModifier.PACKAGE, GraphNodeCodeAccessModifier.PUBLIC });
	private final GraphNodeCodeAccessModifier accessModifier;
	private final GraphEdgeHas classNameEdge;
	private final GraphNodeClassStereotype stereotype;

	/**
	 * Initialises a new instance of {@link GraphNodeClass}.
	 * 
	 * @param graph     {@link Graph} The graph that contains the node.
	 * @param className The name of the Class.
	 * @throws ArgumentNullException Thrown if graph or className is null.
	 */
	public GraphNodeClass(Graph graph, GraphNodeIdentifier className) throws ArgumentNullException {
		this(graph, className, GraphNodeCodeAccessModifier.PACKAGE);
	}

	/**
	 * Initialises a new instance of {@link GraphNodeClass}.
	 * 
	 * @param graph          {@link Graph} The graph that contains the node.
	 * @param className      The name of the Class.
	 * @param accessModifier The access modifier of the Class. Only PACKAGE and
	 *                       PUBLIC are allowed.
	 * @throws ArgumentNullException Thrown if graph, className or accessModifier is
	 *                               null.
	 */
	public GraphNodeClass(Graph graph, GraphNodeIdentifier className, GraphNodeCodeAccessModifier accessModifier)
			throws ArgumentNullException, ArgumentEmptyException {
		this(graph, className, accessModifier, null);
	}

	/**
	 * Initialises a new instance of {@link GraphNodeClass}.
	 * 
	 * @param graph          {@link Graph} The graph that contains the node.
	 * @param className      The name of the Class.
	 * @param accessModifier The access modifier of the Class. Only PACKAGE and
	 *                       PUBLIC are allowed.
	 * @param stereotype     The stereotype of the Class.
	 * @throws ArgumentNullException Thrown if graph or className is null.
	 */
	public GraphNodeClass(
			Graph graph,
			GraphNodeIdentifier className,
			GraphNodeCodeAccessModifier accessModifier,
			GraphNodeClassStereotype stereotype) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(graph, "graph");
		ArgumentGuard.requireNotNull(className, "className");
		ArgumentGuard.requireItemOf(
				accessModifier,
				"accessModifier",
				ACCESS_MODIFIERS_PERMITTED,
				"accessModifiersPermitted");
		super(graph);
		this.classNameEdge =
				this.graph.computeEdge(
						this,
						className,
						(source, destination) -> new GraphEdgeHas(source, destination),
						GraphEdgeHas.class);
		this.accessModifier = accessModifier;
		this.stereotype = stereotype;
	}

	@Override
	public GraphNodeBase clone(Graph graph) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(graph, "graph");
		return new GraphNodeClass(graph, (GraphNodeIdentifier) this.classNameEdge.getDestinationNode().clone(graph));
	}

	/**
	 * If an attribute with attributeName is already present, it is returned,
	 * otherwise a new attribute with attributeName is created and added to this
	 * class.
	 * 
	 * @param attributeName The name of the attribute to either get or add.
	 * @return The attribute node with attributeName that either already existed or
	 *         was added to the class.
	 * @throws ArgumentNullException  Thrown if attributeName is null.
	 * @throws ArgumentEmptyException Thrown if attributeName is empty or contains
	 *                                only white spaces.
	 */
	public GraphNodeAttribute computeAttributeNode(String attributeName)
			throws ArgumentNullException, ArgumentEmptyException {
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(attributeName, "attributeName");
		return this.getAttributeNode(attributeName).or(() -> {
			final var node =
					new GraphNodeAttribute(
							this.graph,
							GraphNodeIdentifier.computeIdentifier(this.graph, attributeName));
			this.has(node);
			return Optional.of(node);
		}).get();
	}

	/**
	 * Attempts to get an operation node associated with this class, with
	 * operationName and operationParameters as its signature. If it is not found, a
	 * new operation node with operationName and operationParameters is created and
	 * associated with this class node.
	 * 
	 * @param operationName                The name of the operation.
	 * @param operationParameterSignatures The parameter signatures of the
	 *                                     operation.
	 * @param accessModifier               The access modifier of the operation.
	 * @return The operation with operationName and operationParameters, if found,
	 *         otherwise a newly created operation node with operationName and
	 *         operationParameters.
	 * @throws ArgumentNullException Thrown if operationName, operationParameters or
	 *                               accessModifier is null.
	 */
	public GraphNodeOperation computeOperationNode(
			String operationName,
			List<GraphNodeOperationParameterSignature> operationParameterSignatures,
			GraphNodeCodeAccessModifier accessModifier) throws ArgumentNullException, ArgumentEmptyException {
		ArgumentGuard.requireNotNull(operationName, "operationName");
		ArgumentGuard.requireNotNull(operationParameterSignatures, "operationParameters");
		ArgumentGuard.requireNotNull(accessModifier, "accessModifier");
		return this.getOperationNode(operationName, operationParameterSignatures).or(() -> {
			final var operationParameterNodes = new ArrayList<GraphNodeOperationParameter>();
			for (final var operationParameterSignature : operationParameterSignatures) {
				final var operationParameterNode =
						new GraphNodeOperationParameter(
								this.graph,
								GraphNodeIdentifier.computeIdentifier(graph, operationParameterSignature.name()));
				operationParameterNodes.add(operationParameterNode);
			}
			final var node =
					new GraphNodeOperation(
							this.graph,
							GraphNodeIdentifier.computeIdentifier(graph, operationName),
							operationParameterNodes,
							accessModifier);
			this.has(node);
			return Optional.of(node);
		}).get();
	}

	@Override
	public boolean equals(GraphNode other) {
		if (!(other instanceof GraphNodeClass)) {
			return false;
		}
		final var classNode = (GraphNodeClass) other;
		// how much more should be included?
		return this.getClassName().equals(classNode.getClassName());
	}

	/**
	 * Gets the access modifier of the Class.
	 * 
	 * @return The access modifier of the Class.
	 */
	public GraphNodeCodeAccessModifier getAccessModifier() {
		return this.accessModifier;
	}

	/**
	 * Gets the {@link GraphNodeAttribute} with attributeName.
	 * 
	 * @param attributeName The name of the attribute.
	 * @return The {@link GraphNodeAttribute} with attributeName or empty if not
	 *         found.
	 * @throws ArgumentNullException  Thrown if attributeName is null.
	 * @throws ArgumentEmptyException Thrown if attributeName is empty or contains
	 *                                only white spaces.
	 */
	public Optional<GraphNodeAttribute> getAttributeNode(String attributeName)
			throws ArgumentNullException, ArgumentEmptyException {
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(attributeName, "attributeName");
		return this.getAttributeNodes()
				.stream()
				.filter(node -> node.getAttributeName().equals(attributeName))
				.findAny();
	}

	/**
	 * Gets all attribute nodes that are included in the class.
	 * 
	 * @return An unmodifiable set of attribute nodes.
	 */
	public List<GraphNodeAttribute> getAttributeNodes() {
		return this.getEdges(GraphEdgeHas.class)
				.stream()
				.map(edge -> edge.getDestinationNode())
				.filter(node -> GraphNodeAttribute.class.isAssignableFrom(node.getClass()))
				.map(GraphNodeAttribute.class::cast)
				.collect(Collectors.toUnmodifiableList());
	}

	/**
	 * Gets all attribute nodes that are included in the class, sorted by the
	 * specified sort order.
	 * 
	 * @param sortOrder The order in which the attributes should be sorted.
	 * @return A sorted unmodifiable list of attribute nodes.
	 */
	public List<GraphNodeAttribute> getAttributeNodes(SortOrder sortOrder) {
		return this.getAttributeNodes().stream().sorted((a1, a2) -> {
			return switch (sortOrder) {
				case SortOrder.ASCENDING -> a1.getCaption().compareTo(a2.getCaption());
				case SortOrder.DESCENDING -> a2.getCaption().compareTo(a1.getCaption());
				default -> 0;
			};
		}).collect(Collectors.toUnmodifiableList());
	}

	@Override
	public String getCaption() {
		return ((GraphNodeIdentifier) this.classNameEdge.getDestinationNode()).getIdentifier();
	}

	/**
	 * Gets the name of the Class.
	 * 
	 * @return The name of the Class.
	 */
	public String getClassName() {
		return ((GraphNodeIdentifier) this.classNameEdge.getDestinationNode()).getIdentifier();
	}

	/**
	 * Gets the node of the class that generalises this class, wrapped in
	 * {@link Optional}, or if not found an empty {@link Optional}.
	 * 
	 * @return The node of the class that generalises this class.
	 * @throws GraphNodeClassHasMultipleGeneralisationsException Thrown if the class
	 *                                                           node has multiple
	 *                                                           generalisation
	 *                                                           class nodes
	 *                                                           associated with it.
	 */
	public Optional<GraphNodeClass> getGeneralisationClassNode()
			throws GraphNodeClassHasMultipleGeneralisationsException {
		final var generalisingNodes =
				this.getEdges(GraphEdgeIs.class)
						.stream()
						.map(edge -> edge.getDestinationNode())
						.filter(node -> node instanceof GraphNodeClass)
						.map(GraphNodeClass.class::cast)
						.collect(Collectors.toUnmodifiableSet());
		return switch (generalisingNodes.size()) {
			case 0 -> Optional.empty();
			case 1 -> generalisingNodes.stream().findFirst();
			default -> throw new GraphNodeClassHasMultipleGeneralisationsException(this);
		};
	}

	/**
	 * Gets all nodes that represent the Classes that are declared inside the Class
	 * that is represented by this node.
	 * 
	 * @return An unmodifiable set of {@link GraphNodeClass} that represent the
	 *         Classes declared inside the Class that is represented by this node.
	 */
	public Set<GraphNodeClass> getInnerClassNodes() {
		return this.getEdges(GraphEdgeHas.class)
				.stream()
				.map(edge -> edge.getDestinationNode())
				.filter(node -> node instanceof GraphNodeClass)
				.map(GraphNodeClass.class::cast)
				.collect(Collectors.toUnmodifiableSet());
	}

	@Override
	public String getLabel() {
		return "Class";
	}

	/**
	 * Gets the operation node associated with this class, with operationName and
	 * operationParameters as its signature.
	 * 
	 * @param operationName       The name of the operation.
	 * @param operationParameters The parameters of the operation.
	 * @return The operation with operationName and operationParameters, if found,
	 *         otherwise empty.
	 * @throws ArgumentNullException Thrown if operationName or operationParameters
	 *                               is null.
	 */
	public Optional<GraphNodeOperation> getOperationNode(
			String operationName,
			List<GraphNodeOperationParameterSignature> operationParameters)
			throws ArgumentNullException, ArgumentEmptyException {
		ArgumentGuard.requireNotNull(operationName, "operationName");
		ArgumentGuard.requireNotNull(operationParameters, "operationParameters");
		return this.getOperationNodes()
				.stream()
				.filter(node -> node.matches(operationName, operationParameters))
				.findAny();
	}

	/**
	 * Gets all operation nodes that are included in the class.
	 * 
	 * @return A set of operation nodes. The set is not modifiable.
	 */
	public List<GraphNodeOperation> getOperationNodes() {
		return this.getEdges(GraphEdgeHas.class)
				.stream()
				.map(edge -> edge.getDestinationNode())
				.filter(node -> node instanceof GraphNodeOperation)
				.map(GraphNodeOperation.class::cast)
				.collect(Collectors.toUnmodifiableList());
	}

	/**
	 * Gets all operation nodes that are included in the class, sorted by the
	 * specified sort order.
	 * 
	 * @param sortOrder The order in which the operations should be sorted.
	 * @return A sorted list of operation nodes. The list is not modifiable.
	 */
	public List<GraphNodeOperation> getOperationNodes(SortOrder sortOrder) {
		return this.getOperationNodes().stream().sorted((o1, o2) -> {
			return switch (sortOrder) {
				case SortOrder.ASCENDING -> o2.getCaption().compareTo(o1.getCaption());
				case SortOrder.DESCENDING -> o1.getCaption().compareTo(o2.getCaption());
				default -> 0;
			};
		}).collect(Collectors.toUnmodifiableList());
	}

	/**
	 * Attempts to get a package node associated with this class, indicating that
	 * the package contains the class.
	 * 
	 * @return The package node associated with this class wrapped in
	 *         {@link Optional<GraphNodePackage>}, representing the package that
	 *         contains the class. If no association is found, returns an empty
	 *         {@link Optional<GraphNodePackage>}.
	 */
	public Optional<GraphNodePackage> getPackageNode() {
		return this.getEdgesIncoming(GraphEdgeHas.class)
				.stream()
				.map(edge -> edge.getSourceNode())
				.filter(GraphNodePackage.class::isInstance)
				.map(GraphNodePackage.class::cast)
				.findAny();
	}

	/**
	 * Gets nodes that represent specialisation classes of the class that is
	 * represented by this node, if any.
	 * 
	 * @return An unmodifiable set of nodes that represent specialisation classes of
	 *         the class that is represented by this node, if any.
	 */
	public Set<GraphNodeClass> getSpecialisationClassNodes() {
		return this.getEdgesIncoming(GraphEdgeIs.class)
				.stream()
				.map(edge -> edge.getSourceNode())
				.filter(GraphNodeClass.class::isInstance)
				.map(GraphNodeClass.class::cast)
				.collect(Collectors.toUnmodifiableSet());
	}

	/**
	 * Gets the stereotype of the affected Class.
	 * 
	 * @return The stereotype of the affected Class.
	 */
	public GraphNodeClassStereotype getStereotype() {
		return this.stereotype;
	}

	/**
	 * Indicates that the Class owns an Attribute.
	 * 
	 * @param attributeNode The Attribute that is owned by the Class.
	 * @return The edge that connects the Class and the Attribute.
	 * @throws ArgumentNullException Thrown if attributeNode is null.
	 */
	public GraphEdgeHas has(GraphNodeAttribute attributeNode) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(attributeNode, "attributeNode");
		return this.graph.computeEdge(
				this,
				attributeNode,
				(sourceNode, destinationNode) -> new GraphEdgeHas(sourceNode, destinationNode),
				GraphEdgeHas.class);

	}

	/**
	 * Indicates that the Class has an inner class that is represented by classNode.
	 * 
	 * @param classNode The Class node that represents the inner class.
	 * @return The edge that connects the Class and the inner Class node.
	 * @throws ArgumentNullException Thrown if classNode is null.
	 */
	public GraphEdgeHas has(GraphNodeClass classNode) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(classNode, "classNode");
		return this.graph.computeEdge(
				this,
				classNode,
				(sourceNode, destinationNode) -> new GraphEdgeHas(sourceNode, destinationNode),
				GraphEdgeHas.class);
	}

	/**
	 * Indicates that the Class owns an Operation.
	 * 
	 * @param operationNode The Operation that is owned by the Class.
	 * @return The edge that connects the Class and the Operation.
	 * @throws ArgumentNullException Thrown if operationNode is null.
	 */
	public GraphEdgeHas has(GraphNodeOperation operationNode) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(operationNode, "operationNode");
		return this.graph.computeEdge(
				this,
				operationNode,
				(sourceNode, destinationNode) -> new GraphEdgeHas(sourceNode, destinationNode),
				GraphEdgeHas.class);
	}

	/**
	 * Indicates that the Class is a specialisation of a generalised Class.
	 * 
	 * @param generalisedClassNode The generalised Class.
	 * @return The edge that connects the generalised and specialised Classes.
	 * @throws ArgumentNullException Thrown if generalisedClassNode is null.
	 */
	public GraphEdgeIs is(GraphNodeClass generalisedClassNode) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(generalisedClassNode, "generalisedClassNode");
		return this.graph.computeEdge(
				this,
				generalisedClassNode,
				(sourceNode, destinationNode) -> new GraphEdgeIs(sourceNode, destinationNode),
				GraphEdgeIs.class);
	}

	/**
	 * Indicates that the Class implements an Interface.
	 * 
	 * @param interfaceNode The Interface that is implemented by the current Class.
	 * @return The edge that connects the Class and the implemented Interface.
	 * @throws ArgumentNullException Thrown if interfaceNode is null.
	 */
	public GraphEdgeIs is(GraphNodeInterface interfaceNode) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(interfaceNode, "interfaceNode");
		return this.graph.computeEdge(
				this,
				interfaceNode,
				(sourceNode, destinationNode) -> new GraphEdgeIs(sourceNode, destinationNode),
				GraphEdgeIs.class);
	}

	@Override
	public String toString() {
		final var stringBuilder = new StringBuilder();

		// Class name
		final var className = this.getClassName();
		final var classAccessModifier = this.getAccessModifier().toString();
		stringBuilder.append("Class node '" + className + "' (" + classAccessModifier + ");\r\n");

		// Attributes
		stringBuilder.append("// Attributes\r\n");
		final var attributeNodes = this.getAttributeNodes();
		for (final var attributeNode : attributeNodes) {
			final var attributeAccessModifier = attributeNode.getAccessModifier().toString();
			stringBuilder.append("- " + attributeNode.getAttributeName() + " (" + attributeAccessModifier + ")\r\n");
		}
		stringBuilder.append("\r\n");

		// Operations
		stringBuilder.append("// Operations\r\n");
		final var operationNodes = this.getOperationNodes();
		for (final var operationNode : operationNodes) {
			final var operationAccessModifier = operationNode.getAccessModifier().toString();
			stringBuilder.append("- " + operationNode.getOperationName() + " (" + operationAccessModifier + ")\r\n");
		}

		return stringBuilder.toString();
	}
}