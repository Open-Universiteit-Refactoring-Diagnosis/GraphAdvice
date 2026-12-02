package nl.ou.refactoring.advice.api.mechanics;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;

/**
 * A {@link GraphNodeOperation} operation that is renamed to
 * {@link GraphNodeOperation} operationRenamed.
 * 
 * @param operation The {@link GraphNodeOperation} that is renamed.
 * @param operation The renamed {@link GraphNodeOperation}.
 * @throws ArgumentNullException Thrown if operation or operationRenamed is
 *                               null.
 */
public final record GraphOperationRename(GraphNodeOperation operation, GraphNodeOperation operationRenamed) {
	public GraphOperationRename {
		ArgumentGuard.requireNotNull(operation, "operation");
		ArgumentGuard.requireNotNull(operationRenamed, "operationRenamed");
	}
}
