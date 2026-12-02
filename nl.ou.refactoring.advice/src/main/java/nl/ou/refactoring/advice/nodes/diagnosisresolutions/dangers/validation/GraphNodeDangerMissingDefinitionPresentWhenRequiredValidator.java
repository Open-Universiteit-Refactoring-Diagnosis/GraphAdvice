package nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCode;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveClass;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveField;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveMethod;
import nl.ou.refactoring.advice.validation.GraphValidationResult;
import nl.ou.refactoring.advice.validation.GraphValidator;

/**
 * Validates whether Missing Definition risk nodes are present where they are
 * expected.
 */
public final class GraphNodeDangerMissingDefinitionPresentWhenRequiredValidator implements GraphValidator {
	/**
	 * A singleton instance of {@link GraphNodeDangerMissingDefinitionPresentWhenRequiredValidator}.
	 */
	public static final GraphNodeDangerMissingDefinitionPresentWhenRequiredValidator INSTANCE = new GraphNodeDangerMissingDefinitionPresentWhenRequiredValidator();

	private static void validateAttributes(final Graph graph, final List<GraphValidationResult> results) {
		final var removeFieldNodes = graph.getNodes(GraphNodeMicrostepRemoveField.class);
		for (final var removeFieldNode : removeFieldNodes) {
			// TODO find references, add validation result for each reference
		}
	}

	private static void validateClasses(final Graph graph, final List<GraphValidationResult> results) {
		final var removeClassNodes = graph.getNodes(GraphNodeMicrostepRemoveClass.class);
		for (final var removeClassNode : removeClassNodes) {
			final var classNodeRemoved = removeClassNode.getClassNode();
			// TODO find references, add validation result for each reference
		}
	}

	private static void validateOperations(final Graph graph, final List<GraphValidationResult> results) {
		final var removeMethodNodes = graph.getNodes(GraphNodeMicrostepRemoveMethod.class);
		for (final var removeMethodNode : removeMethodNodes) {
			final var operationNodeRemoved = removeMethodNode.getOperationNode();
			final var invocations =
				operationNodeRemoved
					.getInvocations()
					.stream()
					.map(GraphNodeCode.class::cast)
					.collect(Collectors.toUnmodifiableSet());
			final var validationResult =
				new GraphNodeDangerMissingDefinitionPresentWhenRequiredValidationResult(
					graph,
					invocations,
					operationNodeRemoved,
					false
				);
			results.add(validationResult);
		}
	}
	
	/**
	 * Initialises a new instance of
	 * {@link GraphNodeDangerMissingDefinitionPresentWhenRequiredValidator}.
	 */
	private GraphNodeDangerMissingDefinitionPresentWhenRequiredValidator() {
		// NOOP
	}
	
	@Override
	public List<GraphValidationResult> validate(Graph graph) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(graph, "graph");
		
		final var results = new ArrayList<GraphValidationResult>();
		
		validateClasses(graph, results);
		validateOperations(graph, results);
		validateAttributes(graph, results);
		
		return results;
	}
}