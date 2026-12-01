package nl.ou.refactoring.advice.nodes.mechanics;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;

/**
 * Represents a mechanics node in a Refactoring Advice Graph (RAG) that performs
 * an action that will manipulate the code context when the refactoring is
 * executed.
 */
public abstract class GraphNodeMechanicAction extends GraphNodeMechanic {
	/**
	 * Initialises a new instance of {@link GraphNodeMechanicAction}.
	 * 
	 * @param graph The graph that contains the node.
	 * @throws ArgumentNullException Thrown if graph is null.
	 */
	public GraphNodeMechanicAction(Graph graph) throws ArgumentNullException {
		super(graph);
	}
}
