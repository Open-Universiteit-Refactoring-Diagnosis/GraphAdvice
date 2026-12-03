package nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCode;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDangerMissingInheritedDefinition;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddMethod;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveMethod;
import nl.ou.refactoring.advice.validation.GraphValidationResult;
import nl.ou.refactoring.advice.validation.GraphValidator;

public final class GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidator implements GraphValidator {
	/**
	 * A singleton instance of
	 * {@link GraphNodeDangerMissingDefinitionPresentWhenRequiredValidator}.
	 */
	public static final GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidator INSTANCE =
			new GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidator();

	private static void validateOperations(final Graph graph, final List<GraphValidationResult> results) {
		final var removeMethodNodes = graph.getNodes(GraphNodeMicrostepRemoveMethod.class);
		for (final var removeMethodNode : removeMethodNodes) {
			final var operationNodeRemoved = removeMethodNode.getOperationNode();
			final var operationRemovedDeclaringClassNodeOptional = operationNodeRemoved.getClassNode();
			if (operationRemovedDeclaringClassNodeOptional.isEmpty()) {
				continue; // TODO is this unexpected?
			}

			final var operationRemovedDeclaringClassNode = operationRemovedDeclaringClassNodeOptional.get();

			// TODO this should be done for the entire hierarchy, not just the direct
			// ancestor.
			/*
			 * Find the corresponding "Add Method" microstep, the operation node that was
			 * added, its declaring class' super class, and ascertain that this is the same
			 * class as the declaring class of the removed class.
			 */
			final var addMethodNodes = removeMethodNode.getRelated();
			if (addMethodNodes.size() == 0) {
				continue; // TODO is this unexpected?
			}
			if (addMethodNodes.size() > 1) {
				continue; // TODO what do we have here if not a "move" mechanic?
			}
			// TODO validate that the microstep is indeed an "Add Method" microstep?
			final var addMethodNode = (GraphNodeMicrostepAddMethod) addMethodNodes.stream().findFirst().get();

			final var operationAddedNodeOptional = addMethodNode.getOperationNode();
			if (operationAddedNodeOptional.isEmpty()) {
				continue; // TODO is this unexpected?
			}
			final var operationAddedNode = operationAddedNodeOptional.get();
			final var operationAddedDeclaringClassNodeOptional = operationAddedNode.getClassNode();
			if (operationAddedDeclaringClassNodeOptional.isEmpty()) {
				continue; // TODO is this unexpected?
			}
			final var operationAddedDeclaringClassNode = operationAddedDeclaringClassNodeOptional.get();
			final var operationAddedSuperClassNodeOptional =
					operationAddedDeclaringClassNode.getGeneralisationClassNode();
			if (operationAddedSuperClassNodeOptional.isEmpty()) {
				continue; // TODO valid validation result?
			}
			final var operationAddedSuperClassNode = operationAddedSuperClassNodeOptional.get();
			// TODO this should take the entire hierarchy into account, not just the
			// siblings.
			final var operationAddedSiblingClassNodes =
					operationRemovedDeclaringClassNode.getSpecialisationClassNodes()
							.stream()
							.filter(
									(specialisation) -> !specialisation.equals(operationAddedDeclaringClassNode)
											&& !specialisation.getOperationNodes()
													.stream()
													.anyMatch((operation) -> operation.equals(operationNodeRemoved)))
							.collect(Collectors.toUnmodifiableSet());
			// TODO fill the set with each class that now misses an implicitly or explicitly
			// (with code attribute) inherited definition of the removed method.
			final Set<GraphNodeCode> descendantsBranches =
					operationAddedSiblingClassNodes.stream()
							.map(GraphNodeCode.class::cast)
							.collect(Collectors.toUnmodifiableSet());
			if (operationAddedSuperClassNode.equals(operationRemovedDeclaringClassNode)
					&& !operationAddedSiblingClassNodes.isEmpty()) {
				final var removeMethodNodeDangers = removeMethodNode.getDangers();
				final var missingInheritedDefinitionDangers =
						removeMethodNodeDangers.stream()
								.filter(GraphNodeDangerMissingInheritedDefinition.class::isInstance)
								.collect(Collectors.toUnmodifiableSet());
				final var isValid = missingInheritedDefinitionDangers.size() > 0;
				results.add(
						new GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidationResult(
								graph,
								descendantsBranches,
								operationNodeRemoved,
								isValid));
			} else {
				results.add(
						new GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidationResult(
								graph,
								descendantsBranches,
								operationNodeRemoved,
								true));
			}
		}
	}

	private GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidator() {
		// NOOP
	}

	@Override
	public List<GraphValidationResult> validate(Graph graph) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(graph, "graph");

		final var results = new ArrayList<GraphValidationResult>();

		validateOperations(graph, results);

		return results;
	}
}