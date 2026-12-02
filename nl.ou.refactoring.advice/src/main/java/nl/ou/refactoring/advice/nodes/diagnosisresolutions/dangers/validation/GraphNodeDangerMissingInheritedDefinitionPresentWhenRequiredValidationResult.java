package nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.validation;

import java.util.Collections;
import java.util.Set;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCode;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDangerMissingInheritedDefinition;
import nl.ou.refactoring.advice.validation.GraphValidationFixableResult;
import nl.ou.refactoring.advice.validation.GraphValidationResultFixFailedException;

/**
 * A validation result that indicates whether a Missing Inherited Definition
 * danger node is missing when it is expected.
 */
public final class GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidationResult
		extends GraphValidationFixableResult {
	private final GraphNodeCode missingNode;
	private final Set<GraphNodeCode> referredNodes;

	/**
	 * Initialises a new instance of
	 * {@link GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidationResult}.
	 * 
	 * @param graph         The Refactoring Advice Graph (RAG) {@link Graph} that is
	 *                      being validated.
	 * @param referredNodes The Code Context nodes that are affected by the danger.
	 * @param missingNode   The Code Context node that represents the inherited
	 *                      definition that will be missing.
	 * @param isValid       Indicates whether the validation had a positive result.
	 * @throws ArgumentNullException Thrown if graph, referredNodes or missingNode
	 *                               is null.
	 */
	public GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidationResult(
			final Graph graph,
			final Set<GraphNodeCode> referredNodes,
			final GraphNodeCode missingNode,
			boolean isValid) throws ArgumentNullException {
		super(graph, isValid);
		ArgumentGuard.requireNotNull(referredNodes, "referringNodes");
		ArgumentGuard.requireNotNull(missingNode, "missingNode");
		this.referredNodes = Collections.unmodifiableSet(referredNodes);
		this.missingNode = missingNode;
	}

	@Override
	public Graph fix(boolean cloneGraph) throws GraphValidationResultFixFailedException {
		var graph = this.getGraph();
		if (cloneGraph) {
			graph = graph.clone(graph.getRefactoringName());
		}

		final var dangerNode = new GraphNodeDangerMissingInheritedDefinition(graph);

		switch (this.missingNode) {
			case GraphNodeOperation operationNode: {
				final var microstep = operationNode.getRemovedBy().get();
				microstep.causes(dangerNode);
				dangerNode.affects(operationNode);
				break;
			}
			default: {
				throw new GraphNodeCodeDangerFixNotSupportedException(this.missingNode);
			}
		}

		for (final var referredNode : this.referredNodes) {
			switch (referredNode) {
				case GraphNodeClass classNode: {
					dangerNode.affects(classNode);
					break;
				}
				default: {
					throw new GraphNodeCodeDangerFixNotSupportedException(referredNode);
				}
			}
		}

		return graph;
	}

	/**
	 * Gets the node that represents the inherited definition that will be missing.
	 * 
	 * @return The {@link GraphNodeCode} node that represents the inherited
	 *         definition that will be missing.
	 */
	public GraphNodeCode getMissingNode() {
		return this.missingNode;
	}

	/**
	 * Gets the referred nodes that are involved in the Missing Inherited Definition
	 * danger.
	 * 
	 * @return An unmodifiable set of {@link GraphNodeCode} that are involved in the
	 *         Missing Inherited Definition Danger.
	 */
	public Set<GraphNodeCode> getReferredNodes() {
		return this.referredNodes;
	}
}
