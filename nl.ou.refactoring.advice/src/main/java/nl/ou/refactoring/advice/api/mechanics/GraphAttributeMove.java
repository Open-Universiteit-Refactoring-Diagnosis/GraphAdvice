package nl.ou.refactoring.advice.api.mechanics;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeAttribute;

/**
 * A pair of {@link GraphNodeAttribute}, one is the origin, the other is the
 * destination, of a move mechanic in a refactoring.
 * 
 * @param attributeOrigin      The {@link GraphNodeAttribute} that is moved.
 * @param attributeDestination The {@link GraphNodeAttribute} that has been
 *                             added to the Refactoring Advice Graph (RAG) to
 *                             represent the moved attribute's destination.
 * @throws ArgumentNullException Thrown if attributeOrigin or
 *                               attributeDestination is null.
 */
public final record GraphAttributeMove(GraphNodeAttribute attributeOrigin, GraphNodeAttribute attributeDestination) {
	public GraphAttributeMove {
		ArgumentGuard.requireNotNull(attributeOrigin, "attributeOrigin");
		ArgumentGuard.requireNotNull(attributeDestination, "attributeDestination");
	}
}
