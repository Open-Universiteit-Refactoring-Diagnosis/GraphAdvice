package nl.ou.refactoring.advice.api.mechanics;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;

/**
 * A pair of {@link GraphNodeOperation}, one is the origin, the other is the
 * destination, of a move mechanic in a refactoring.
 * 
 * @param operationOrigin      The {@link GraphNodeOperation} that is moved.
 * @param operationDestination The {@link GraphNodeOperation} that has been
 *                             added to the Refactoring Advice Graph (RAG) to
 *                             represent the moved operation's destination.
 * @throws ArgumentNullException Thrown if operationOrigin or
 *                               operationDestination is null.
 */
public final record GraphOperationMove(GraphNodeOperation operationOrigin, GraphNodeOperation operationDestination) {
	public GraphOperationMove {
		ArgumentGuard.requireNotNull(operationOrigin, "operationOrigin");
		ArgumentGuard.requireNotNull(operationDestination, "operationDestination");
	}
}
