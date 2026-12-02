package nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.edges.diagnosisresolutions.GraphEdgeAffects;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;

/**
 * A node in a Refactoring Advice Graph (RAG) that represents a "Missing
 * Inherited Definition" danger.
 */
public final class GraphNodeDangerMissingInheritedDefinition extends GraphNodeDanger {
	/**
	 * Initialises a new instance of
	 * {@link GraphNodeDangerMissingInheritedDefinition}.
	 * 
	 * @param graph The Refactoring Advice Graph (RAG).
	 * @throws ArgumentNullException Thrown if graph is null.
	 */
	public GraphNodeDangerMissingInheritedDefinition(Graph graph) throws ArgumentNullException {
		super(graph);
	}

	/**
	 * Indicates that the "Missing Inherited Definition" affects a Class.
	 * 
	 * @param classNode The affected Class.
	 * @return The edge that connects the "Missing Inherited Definition" danger and
	 *         the affected Class.
	 * @throws ArgumentNullException Thrown if classNode is null.
	 */
	public GraphEdgeAffects affects(GraphNodeClass classNode) throws ArgumentNullException {
		return this.graph.computeEdge(
				this,
				classNode,
				(source, destination) -> new GraphEdgeAffects(source, destination),
				GraphEdgeAffects.class);
	}

	/**
	 * Indicates that the "Missing Inherited Definition" affects an Operation.
	 * 
	 * @param operationNode The affected Operation.
	 * @return The edge that connects the "Missing Inherited Definition" danger and
	 *         the affected Operation.
	 * @throws ArgumentNullException Thrown if operationNode is null.
	 */
	public GraphEdgeAffects affects(GraphNodeOperation operationNode) throws ArgumentNullException {
		return this.graph.computeEdge(
				this,
				operationNode,
				(source, destination) -> new GraphEdgeAffects(source, destination),
				GraphEdgeAffects.class);
	}

	@Override
	public GraphNodeDangerMissingInheritedDefinition clone(Graph graph) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(graph, "graph");
		return new GraphNodeDangerMissingInheritedDefinition(graph);
	}
}