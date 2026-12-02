package nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.validation;

import java.util.Collections;
import java.util.Set;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.edges.mechanics.GraphEdgeRemoves;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCode;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeAttribute;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDangerMissingDefinition;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostep;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveClass;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveField;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveMethod;
import nl.ou.refactoring.advice.validation.GraphValidationFixableResult;
import nl.ou.refactoring.advice.validation.GraphValidationResultFixFailedException;

/**
 * A validation result that indicates whether a Missing Definition danger node
 * is missing when it is expected.
 */
public final class GraphNodeDangerMissingDefinitionPresentWhenRequiredValidationResult
		extends GraphValidationFixableResult {
	private final Set<GraphNodeCode> referringNodes;
	private final GraphNodeCode referredNode;

	/**
	 * Initialises a new instance of
	 * {@link GraphNodeDangerMissingDefinitionPresentWhenRequiredValidationResult}.
	 * 
	 * @param graph          The Refactoring Advice Graph (RAG) {@link Graph} that
	 *                       is being validated.
	 * @param referringNodes The nodes that refer to the referred node.
	 * @param referredNode   The node that is being referred to.
	 * @param isValid        Indicates whether the validation had a positive result.
	 * @throws ArgumentNullException Thrown if graph, referringNodes or referredNode
	 *                               is null.
	 */
	public GraphNodeDangerMissingDefinitionPresentWhenRequiredValidationResult(
			Graph graph,
			Set<GraphNodeCode> referringNodes,
			GraphNodeCode referredNode,
			boolean isValid) throws ArgumentNullException {
		super(graph, isValid);
		ArgumentGuard.requireNotNull(referringNodes, "referringNode");
		ArgumentGuard.requireNotNull(referredNode, "referredNode");
		this.referringNodes = Collections.unmodifiableSet(referringNodes);
		this.referredNode = referredNode;
	}

	/**
	 * Gets the referring nodes that are referring to a missing definition.
	 * 
	 * @return The referring nodes that are referring to a missing a definition.
	 */
	public Set<GraphNodeCode> getReferringNodes() {
		return this.referringNodes;
	}

	/**
	 * Gets the referred node that is missing.
	 * 
	 * @return The referred node that is missing.
	 */
	public GraphNodeCode getReferredNode() {
		return this.referredNode;
	}

	@Override
	public Graph fix(boolean cloneGraph) throws GraphValidationResultFixFailedException {
		var graph = this.getGraph();
		if (cloneGraph) {
			graph = graph.clone(graph.getRefactoringName());
		}

		final var dangerNode = new GraphNodeDangerMissingDefinition(graph);

		switch (this.referredNode) {
			case GraphNodeAttribute attributeNode: {
				final var microstep = getMicrostep(attributeNode, GraphNodeMicrostepRemoveField.class);
				microstep.causes(dangerNode);
				dangerNode.affects(attributeNode);
				break;
			}
			case GraphNodeOperation operationNode: {
				final var microstep = getMicrostep(operationNode, GraphNodeMicrostepRemoveMethod.class);
				microstep.causes(dangerNode);
				dangerNode.affects(operationNode);
				break;
			}
			case GraphNodeClass classNode: {
				final var microstep = getMicrostep(classNode, GraphNodeMicrostepRemoveClass.class);
				microstep.causes(dangerNode);
				dangerNode.affects(classNode);
				break;
			}
			default: {
				throw new GraphNodeCodeDangerFixNotSupportedException(this.referredNode);
			}
		}

		return graph;
	}

	private static <TMicrostep extends GraphNodeMicrostep> TMicrostep getMicrostep(
			GraphNodeCode codeNode,
			Class<TMicrostep> nodeClassType) throws GraphNodeCodeMicrostepNotFoundException {
		return codeNode.getEdgesIncoming(GraphEdgeRemoves.class)
				.stream()
				.map((edge) -> edge.getSourceNode())
				.filter(nodeClassType::isInstance)
				.map(nodeClassType::cast)
				.findAny()
				.orElseThrow(() -> new GraphNodeCodeMicrostepNotFoundException(codeNode));
	}
}
