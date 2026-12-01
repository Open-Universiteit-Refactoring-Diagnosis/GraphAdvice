package nl.ou.refactoring.advice.api.mechanics;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.support.ParameterDeclarations;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddMethod;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveMethod;

final class AdviceApiMechanicsGetMicrostepSingleTestArgumentsProvider implements ArgumentsProvider {
	private static Arguments getMicrostepSingleHappy() {
		final Runnable testExecutor = () -> {
			final var graph = new Graph("Graph with single microstep");
			final var startNode = graph.start();
			final var addMethod = new GraphNodeMicrostepAddMethod(graph);
			startNode.precedes(addMethod);
			addMethod.finalises();

			final var microstepNode = AdviceApiMechanics.getMicrostepSingle(graph, GraphNodeMicrostepAddMethod.class);
			assertNotNull(microstepNode);
		};

		return Arguments.of(testExecutor);
	}

	private static Arguments getMicrostepSingleDifferentType() {
		final Runnable testExecutor = () -> {
			final var graph = new Graph("Graph with different microstep");
			final var startNode = graph.start();
			final var removeMethod = new GraphNodeMicrostepRemoveMethod(graph);
			startNode.precedes(removeMethod);
			removeMethod.finalises();

			assertThrows(AdviceApiMechanicsMicrostepNotSingleException.class, () -> {
				AdviceApiMechanics.getMicrostepSingle(graph, GraphNodeMicrostepAddMethod.class);
			});
		};

		return Arguments.of(testExecutor);
	}

	private static Arguments getMicrostepSingleNoMicrostep() {
		final Runnable testExecutor = () -> {
			final var graph = new Graph("Graph with no microstep");
			final var startNode = graph.start();
			startNode.finalises(); // empty refactoring, just a start and end node.

			assertThrows(AdviceApiMechanicsMicrostepNotSingleException.class, () -> {
				AdviceApiMechanics.getMicrostepSingle(graph, GraphNodeMicrostepAddMethod.class);
			});
		};

		return Arguments.of(testExecutor);
	}

	@Override
	public Stream<? extends Arguments> provideArguments(ParameterDeclarations parameters, ExtensionContext context)
			throws Exception {
		return Stream.of(getMicrostepSingleHappy(), getMicrostepSingleDifferentType(), getMicrostepSingleNoMicrostep());
	}
}
