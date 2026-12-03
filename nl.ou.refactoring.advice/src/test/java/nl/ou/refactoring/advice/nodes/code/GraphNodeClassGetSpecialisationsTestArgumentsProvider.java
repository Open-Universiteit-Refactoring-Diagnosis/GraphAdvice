package nl.ou.refactoring.advice.nodes.code;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.support.ParameterDeclarations;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;
import nl.ou.refactoring.advice.nodes.code.tokens.GraphNodeIdentifier;

final class GraphNodeClassGetSpecialisationsTestArgumentsProvider implements ArgumentsProvider {
	@Override
	public Stream<? extends Arguments> provideArguments(ParameterDeclarations parameters, ExtensionContext context)
			throws Exception {
		return Stream.of(createNoSpecialisations(), createOneSpecialisation(), createTwoSpecialisations());
	}

	private static Arguments createNoSpecialisations() {
		final var graph = new Graph("No specialisations");
		final var graphNodePackage = new GraphNodePackage(graph, GraphNodeIdentifier.computeIdentifier(graph, "test"));
		final var graphNodeClass = new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "testClass"));
		graphNodePackage.has(graphNodeClass);

		final var expected = new HashSet<GraphNodeClass>();

		return Arguments.of(graphNodeClass, expected);
	}

	private static Arguments createOneSpecialisation() {
		final var graph = new Graph("No specialisations");
		final var graphNodePackage = new GraphNodePackage(graph, GraphNodeIdentifier.computeIdentifier(graph, "test"));
		final var graphNodeClass = new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "testClass"));
		graphNodePackage.has(graphNodeClass);

		final var graphNodeClassSpecialisation1 =
				new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "testClassSpecialisation1"));
		graphNodePackage.has(graphNodeClassSpecialisation1);
		graphNodeClassSpecialisation1.is(graphNodeClass);
		final var expected = Set.of(graphNodeClassSpecialisation1);

		return Arguments.of(graphNodeClass, expected);
	}

	private static Arguments createTwoSpecialisations() {
		final var graph = new Graph("No specialisations");
		final var graphNodePackage = new GraphNodePackage(graph, GraphNodeIdentifier.computeIdentifier(graph, "test"));
		final var graphNodeClass = new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "testClass"));
		graphNodePackage.has(graphNodeClass);

		final var graphNodeClassSpecialisation1 =
				new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "testClassSpecialisation1"));
		graphNodePackage.has(graphNodeClassSpecialisation1);
		graphNodeClassSpecialisation1.is(graphNodeClass);
		final var graphNodeClassSpecialisation2 =
				new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "testClassSpecialisation2"));
		graphNodePackage.has(graphNodeClassSpecialisation2);
		graphNodeClassSpecialisation2.is(graphNodeClass);
		final var expected = Set.of(graphNodeClassSpecialisation1, graphNodeClassSpecialisation2);

		return Arguments.of(graphNodeClass, expected);
	}
}
