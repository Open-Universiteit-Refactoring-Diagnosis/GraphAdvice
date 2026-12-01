package nl.ou.refactoring.advice.api.mechanics;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeAttribute;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostep;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveField;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveMethod;
import nl.ou.refactoring.advice.validation.mechanics.microsteps.GraphNodeMicrostepOperationMissingException;

/**
 * Features for handling the mechanics of a refactoring in a Refactoring Advice
 * Graph (RAG).
 */
public final class AdviceApiMechanics {
	/**
	 * Logs messages for debugging and troubleshooting.
	 */
	private static final Logger LOGGER = LogManager.getLogger(AdviceApiMechanics.class);

	/**
	 * A singleton instance of {@link AdviceApiMechanics}.
	 */
	public static final AdviceApiMechanics INSTANCE = new AdviceApiMechanics();

	/**
	 * Initialises a new instance of {@link AdviceApiMechanics}. This is a singleton
	 * class, so only call this constructor for the singleton instance.
	 */
	private AdviceApiMechanics() {
		// NOOP
	}

	/**
	 * Gets a single "Add Method" microstep from the Refactoring Advice Graph (RAG).
	 * Throws an exception if the graph does not contain exactly one "Add Method"
	 * microstep.
	 * 
	 * @param graph The Refactoring Advice Graph (RAG).
	 * @return
	 * @throws ArgumentNullException
	 * @throws AdviceApiMechanicsMicrostepNotSingleException
	 */
	public static <T extends GraphNodeMicrostep> T getMicrostepSingle(Graph graph, Class<T> microstepClass)
			throws ArgumentNullException, AdviceApiMechanicsMicrostepNotSingleException {
		ArgumentGuard.requireNotNull(graph, "graph");
		LOGGER.debug(
				"Getting single microstep of type '{}' from graph '{}'",
				microstepClass.getName(),
				graph.getRefactoringName());
		return graph.getMicrosteps()
				.stream()
				.filter(microstepClass::isInstance)
				.map(microstepClass::cast)
				.findAny()
				.orElseThrow(() -> new AdviceApiMechanicsMicrostepNotSingleException(microstepClass));
	}

	/**
	 * Gets the {@link GraphAttributeMove} mechanics that move an attribute from one
	 * program location to another.
	 * 
	 * @param graph The Refactoring Advice Graph (RAG) from which to query the move
	 *              mechanics.
	 * @return An unmodifiable set of {@link GraphAttributeMove} that indicates the
	 *         attribute move.
	 * @throws ArgumentNullException Thrown if graph is null.
	 */
	public static Set<GraphAttributeMove> getMovedAttributes(Graph graph) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(graph, "graph");

		final var result = new HashSet<GraphAttributeMove>();
		final var attributeNodes = graph.getNodes(GraphNodeAttribute.class);
		for (final var attributeNode : attributeNodes) {
			final var addedBy = attributeNode.getAddedBy();
			if (addedBy.isEmpty()) {
				continue;
			}
			final var microstepAddField = addedBy.get();
			// TODO Validate that there is only one relationship?
			final var relatesTo = microstepAddField.getRelated().stream().findFirst();
			if (relatesTo.isEmpty()) {
				// TODO Throw exception instead? This may be an atomic addition, not intended to
				// move anything.
				continue;
			}
			// TODO Validate that the node is in fact a "Remove Field" microstep? Or filter
			// others from selection?
			final var microstepRemoveField = (GraphNodeMicrostepRemoveField) relatesTo.get();
			final var fieldRemovedOptional = microstepRemoveField.getAttributeNode();
			if (fieldRemovedOptional.isEmpty()) {
				// TODO Throw exception instead? This is probably unexpected. Remove operation
				// already throws an exception with the analogous method.
				continue;
			}

			final var attributeNodeRemoved = fieldRemovedOptional.get();
			if (attributeNode.equals(attributeNodeRemoved)) {
				result.add(new GraphAttributeMove(attributeNodeRemoved, attributeNode));
			}
		}

		return Collections.unmodifiableSet(result);
	}

	/**
	 * Gets the {@link GraphOperationMove} mechanics that move an operation from one
	 * program location to another.
	 * 
	 * @param graph The Refactoring Advice Graph (RAG) from which to query the move
	 *              mechanics.
	 * @return An unmodifiable set of {@link GraphOperationMove} that indicates the
	 *         operation move.
	 * @throws ArgumentNullException                       Thrown if graph is null.
	 * @throws GraphNodeMicrostepOperationMissingException Thrown if an "Add Method"
	 *                                                     microstep node does not
	 *                                                     have an associated
	 *                                                     {@link GraphNodeOperation}.
	 */
	public static Set<GraphOperationMove> getMovedOperations(Graph graph)
			throws ArgumentNullException, GraphNodeMicrostepOperationMissingException {
		ArgumentGuard.requireNotNull(graph, "graph");

		final var result = new HashSet<GraphOperationMove>();
		final var operationNodes = graph.getNodes(GraphNodeOperation.class);
		for (final var operationNode : operationNodes) {
			final var addedBy = operationNode.getAddedBy();
			if (addedBy.isEmpty()) {
				continue;
			}
			final var microstepAddOperationNode = addedBy.get();
			// TODO Validate that there is only one relationship?
			final var relatesTo = microstepAddOperationNode.getRelated().stream().findFirst();
			if (relatesTo.isEmpty()) {
				// TODO Throw exception instead? This may be an atomic addition, not intended to
				// move anything.
				continue;
			}
			// TODO Validate that the node is in fact a "Remove Method" microstep? Or filter
			// others from selection?
			final var microstepRemoveOperationNode = (GraphNodeMicrostepRemoveMethod) relatesTo.get();

			final var operationNodeRemoved = microstepRemoveOperationNode.getOperationNode();
			if (operationNode.equalsThin(operationNodeRemoved)) {
				result.add(new GraphOperationMove(operationNodeRemoved, operationNode));
			}
		}

		return Collections.unmodifiableSet(result);
	}
}
