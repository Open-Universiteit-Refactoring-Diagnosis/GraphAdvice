package nl.ou.refactoring.advice.nlp.grammar.dangers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import nl.ou.refactoring.advice.GraphPath;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.edges.GraphEdge;
import nl.ou.refactoring.advice.edges.mechanics.GraphEdgeAdds;
import nl.ou.refactoring.advice.edges.mechanics.GraphEdgeRemoves;
import nl.ou.refactoring.advice.nlp.NLPGraphDiagnostics;
import nl.ou.refactoring.advice.nlp.NLPResult;
import nl.ou.refactoring.advice.nlp.grammar.GrammaticalNumber;
import nl.ou.refactoring.advice.nlp.grammar.GrammaticalPerson;
import nl.ou.refactoring.advice.nlp.grammar.GrammaticalRegister;
import nl.ou.refactoring.advice.nlp.grammar.NLPGrammarSentenceBuilder;
import nl.ou.refactoring.advice.nlp.grammar.Sentence;
import nl.ou.refactoring.advice.nlp.grammar.nouns.CommonNoun;
import nl.ou.refactoring.advice.nlp.grammar.nouns.Countability;
import nl.ou.refactoring.advice.nlp.grammar.nouns.NounDeclensionKey;
import nl.ou.refactoring.advice.nlp.grammar.nouns.NounPhrase;
import nl.ou.refactoring.advice.nlp.grammar.nouns.ReferenceNoun;
import nl.ou.refactoring.advice.nlp.grammar.nouns.SemanticClassification;
import nl.ou.refactoring.advice.nlp.grammar.prepositions.Preposition;
import nl.ou.refactoring.advice.nlp.grammar.prepositions.PrepositionalPhrase;
import nl.ou.refactoring.advice.nlp.grammar.verbs.LexicalVerb;
import nl.ou.refactoring.advice.nlp.grammar.verbs.VerbAspect;
import nl.ou.refactoring.advice.nlp.grammar.verbs.VerbConjugationKey;
import nl.ou.refactoring.advice.nlp.grammar.verbs.VerbModality;
import nl.ou.refactoring.advice.nlp.grammar.verbs.VerbPhrase;
import nl.ou.refactoring.advice.nlp.grammar.verbs.VerbTense;
import nl.ou.refactoring.advice.nlp.grammar.verbs.VerbVoice;
import nl.ou.refactoring.advice.nlp.tokens.NLPTokenNotFoundException;
import nl.ou.refactoring.advice.nlp.tokens.Tokens;
import nl.ou.refactoring.advice.nodes.GraphNode;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDanger;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDangerDoubleDefinition;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDangerMissingDefinition;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDangerMissingInheritedDefinition;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemove;
import nl.ou.refactoring.advice.validation.mechanics.RefactoringMustContainStartNodeException;

/**
 * Builds sentences from Refactoring Advice Graph (RAG) paths, sentences that
 * describe dangers.
 */
public final class NLPGrammarDangerSentenceBuilder extends NLPGrammarSentenceBuilder {
	private static List<Sentence> buildDoubleDefinitionDescription(
			GraphNodeDangerDoubleDefinition doubleDefinitionNode,
			GraphPath graphPath,
			Map<String, GraphNode> references) {
		final var sentences = new ArrayList<Sentence>();

		/*
		 * Get the affected nodes, distinguishing the new node and the conflicting
		 * node(s).
		 */
		final var affected = doubleDefinitionNode.getAffected();
		final var cause =
				doubleDefinitionNode.getCause()
						.orElseThrow(() -> new RuntimeException("Could not determine the cause of the risk"));

		// Node added
		final var nodeAdded =
				cause.getEdges(GraphEdgeAdds.class)
						.stream()
						.map(GraphEdge::getDestinationNode)
						.findAny()
						.orElseThrow(() -> new RuntimeException("Could not determine which node is added"));

		// Node removed
		final var nodeMicrostepRemove =
				cause.getRelated()
						.stream()
						.filter(GraphNodeMicrostepRemove.class::isInstance)
						.map(GraphNodeMicrostepRemove.class::cast)
						.findAny()
						.orElseThrow(
								() -> new RuntimeException(
										"Could not find the microstep for removing the element before the rename"));
		final var nodeRemoved =
				nodeMicrostepRemove.getEdges(GraphEdgeRemoves.class)
						.stream()
						.map(GraphEdgeRemoves::getDestinationNode)
						.findAny()
						.orElseThrow(() -> new RuntimeException("Could not determine which node is removed"));
		final var nodeRemovedReferenceString = NLPResult.extractReferenceString(nodeRemoved);
		references.putIfAbsent(nodeRemovedReferenceString, nodeRemoved);
		final var nodeRemovedReferenceNoun = new ReferenceNoun<GraphNode>(nodeRemoved, _ -> nodeRemovedReferenceString);

		// Nodes conflicting
		final var nodeConflicting =
				affected.stream()
						.filter((node) -> node != nodeAdded)
						.findAny()
						.orElseThrow(() -> new RuntimeException("Could not determine which node is conflicting"));
		final var nodeConflictingReferenceString = NLPResult.extractReferenceString(nodeConflicting);
		references.putIfAbsent(nodeConflictingReferenceString, nodeConflicting);
		final var conflictingNoun = new ReferenceNoun<GraphNode>(nodeConflicting, _ -> nodeConflictingReferenceString);

		// Determine what kind of transformation we are dealing with.
		final var isRename = NLPGraphDiagnostics.isRenameRefactoring(graphPath);
		if (isRename) {
			// Node added reference noun
			final var nodeAddedReferenceString = NLPResult.extractReferenceString(nodeAdded);
			references.putIfAbsent(nodeAddedReferenceString, nodeAdded);
			final var nodeAddedReferenceNoun = new ReferenceNoun<GraphNode>(nodeAdded, _ -> nodeAddedReferenceString);

			buildDoubleDefinitionDescriptionRename(
					nodeAddedReferenceNoun,
					nodeRemovedReferenceNoun,
					conflictingNoun,
					sentences);
		} else {
			// Node added reference noun
			ReferenceNoun<GraphNode> nodeAddedReferenceNoun = null;
			switch (nodeAdded) {
				// TODO include attribute
				case GraphNodeOperation operationAddedNode: {
					final var nodeAddedDeclaringClass = operationAddedNode.getClassNode().get();
					final var nodeAddedDeclaringClassReferenceString =
							NLPResult.extractReferenceString(nodeAddedDeclaringClass);
					references.putIfAbsent(nodeAddedDeclaringClassReferenceString, nodeAddedDeclaringClass);
					nodeAddedReferenceNoun =
							new ReferenceNoun<GraphNode>(
									nodeAddedDeclaringClass,
									_ -> nodeAddedDeclaringClassReferenceString);
					break;
				}
				default: {
					final var nodeAddedReferenceString = NLPResult.extractReferenceString(nodeAdded);
					references.putIfAbsent(nodeAddedReferenceString, nodeAdded);
					nodeAddedReferenceNoun = new ReferenceNoun<GraphNode>(nodeAdded, _ -> nodeAddedReferenceString);
				}
			}

			buildDoubleDefinitionDescriptionMove(
					doubleDefinitionNode.getGraph().getRefactoringName(),
					nodeAddedReferenceNoun,
					nodeRemovedReferenceNoun,
					conflictingNoun,
					sentences);
		}

		return sentences;
	}

	private static void buildDoubleDefinitionDescriptionRename(
			final ReferenceNoun<GraphNode> nodeAddedReferenceNoun,
			final ReferenceNoun<GraphNode> nodeRemovedReferenceNoun,
			final ReferenceNoun<GraphNode> conflictingNoun,
			final List<Sentence> sentences) {
		/*
		 * Build the rename sentence:
		 * "Renaming of [GraphNode removed] to [GraphNode added] causes a conflict with [GraphNode conflicting]"
		 */
		final var renameSentence = new Sentence();
		final var renamingNoun =
				new CommonNoun(Tokens.Nouns.Verbal.RENAMING, SemanticClassification.ABSTRACT, Countability.COUNTABLE);
		final var renamingNounPhrase = new NounPhrase(renamingNoun);
		renamingNounPhrase.setDeclension(new NounDeclensionKey(GrammaticalNumber.SINGULAR, GrammaticalRegister.PLAIN));
		final var ofPreposition = new Preposition(Tokens.Prepositions.OF_AGENCY_SUBJECTIVE_GENITIVE);
		final var nodeRemovedNounPhrase = new NounPhrase(nodeRemovedReferenceNoun);
		final var renamingPrepositionalPhrase = new PrepositionalPhrase(ofPreposition, nodeRemovedNounPhrase);
		renamingNounPhrase.setPrepositionalPhrase(renamingPrepositionalPhrase);

		final var toPreposition = new Preposition(Tokens.Prepositions.TO_TARGET_RECIPIENT);
		final var nodeAddedNounPhrase = new NounPhrase(nodeAddedReferenceNoun);
		final var toPrepositionalPhrase = new PrepositionalPhrase(toPreposition, nodeAddedNounPhrase);
		nodeRemovedNounPhrase.setPrepositionalPhrase(toPrepositionalPhrase);

		renameSentence.setNounPhrase(renamingNounPhrase);

		final var causeVerb =
				LexicalVerb.fromToken(Tokens.Verbs.Lexical.CAUSE)
						.orElseThrow(
								() -> new NLPTokenNotFoundException(
										Tokens.Verbs.Lexical.CAUSE,
										Tokens.Verbs.Lexical.class));
		final var causeVerbPhrase = new VerbPhrase(causeVerb);
		causeVerbPhrase.setConjugation(
				new VerbConjugationKey(
						GrammaticalPerson.THIRD,
						GrammaticalNumber.SINGULAR,
						VerbAspect.IMPERFECTIVE,
						VerbModality.INDICATIVE,
						VerbTense.PRESENT,
						VerbVoice.ACTIVE,
						GrammaticalRegister.PLAIN));
		final var conflictNoun =
				CommonNoun.fromToken(Tokens.Nouns.Common.CONFLICT_INCOMPATIBILITY)
						.orElseThrow(
								() -> new NLPTokenNotFoundException(
										Tokens.Nouns.Common.CONFLICT_INCOMPATIBILITY,
										Tokens.Nouns.Common.class));
		final var conflictNounPhrase = new NounPhrase(conflictNoun);
		final var conflictReferenceNounPhrase = new NounPhrase(conflictingNoun);
		final var conflictWithPreposition = new Preposition(Tokens.Prepositions.WITH_AGAINST);
		final var conflictWithPrepositionalPhrase =
				new PrepositionalPhrase(conflictWithPreposition, conflictReferenceNounPhrase);
		conflictNounPhrase.setPrepositionalPhrase(conflictWithPrepositionalPhrase);
		causeVerbPhrase.setNounPhrase(conflictNounPhrase);

		renameSentence.setVerbPhrase(causeVerbPhrase);

		sentences.add(renameSentence);
	}

	private static void buildDoubleDefinitionDescriptionMove(
			String refactoringName,
			final ReferenceNoun<GraphNode> nodeAddedReferenceNoun,
			final ReferenceNoun<GraphNode> nodeRemovedReferenceNoun,
			final ReferenceNoun<GraphNode> conflictingNoun,
			final List<Sentence> sentences) {
		/*
		 * Build the move sentence:
		 * "Moving of [GraphNode removed] to [GraphNode added] causes a conflict with [GraphNode conflicting]"
		 */
		final var moveSentence = new Sentence();
		final var movingNoun =
				new CommonNoun(Tokens.Nouns.Verbal.MOVING, SemanticClassification.ABSTRACT, Countability.COUNTABLE);
		final var movingNounPhrase = new NounPhrase(movingNoun);
		movingNounPhrase.setDeclension(new NounDeclensionKey(GrammaticalNumber.SINGULAR, GrammaticalRegister.PLAIN));
		final var ofPreposition = new Preposition(Tokens.Prepositions.OF_AGENCY_SUBJECTIVE_GENITIVE);
		final var nodeRemovedNounPhrase = new NounPhrase(nodeRemovedReferenceNoun);
		final var movingPrepositionalPhrase = new PrepositionalPhrase(ofPreposition, nodeRemovedNounPhrase);
		movingNounPhrase.setPrepositionalPhrase(movingPrepositionalPhrase);

		final var toPreposition = new Preposition(Tokens.Prepositions.TO_TARGET_RECIPIENT);
		final var nodeAddedNounPhrase = new NounPhrase(nodeAddedReferenceNoun);
		final var toPrepositionalPhrase = new PrepositionalPhrase(toPreposition, nodeAddedNounPhrase);
		nodeRemovedNounPhrase.setPrepositionalPhrase(toPrepositionalPhrase);

		moveSentence.setNounPhrase(movingNounPhrase);

		final var causeVerb =
				LexicalVerb.fromToken(Tokens.Verbs.Lexical.CAUSE)
						.orElseThrow(
								() -> new NLPTokenNotFoundException(
										Tokens.Verbs.Lexical.CAUSE,
										Tokens.Verbs.Lexical.class));
		final var causeVerbPhrase = new VerbPhrase(causeVerb);
		causeVerbPhrase.setConjugation(
				new VerbConjugationKey(
						GrammaticalPerson.THIRD,
						GrammaticalNumber.SINGULAR,
						VerbAspect.IMPERFECTIVE,
						VerbModality.INDICATIVE,
						VerbTense.PRESENT,
						VerbVoice.ACTIVE,
						GrammaticalRegister.PLAIN));
		final var conflictNoun =
				CommonNoun.fromToken(Tokens.Nouns.Common.CONFLICT_INCOMPATIBILITY)
						.orElseThrow(
								() -> new NLPTokenNotFoundException(
										Tokens.Nouns.Common.CONFLICT_INCOMPATIBILITY,
										Tokens.Nouns.Common.class));
		final var conflictNounPhrase = new NounPhrase(conflictNoun);
		final var conflictReferenceNounPhrase = new NounPhrase(conflictingNoun);
		final var conflictWithPreposition = new Preposition(Tokens.Prepositions.WITH_AGAINST);
		final var conflictWithPrepositionalPhrase =
				new PrepositionalPhrase(conflictWithPreposition, conflictReferenceNounPhrase);
		conflictNounPhrase.setPrepositionalPhrase(conflictWithPrepositionalPhrase);
		causeVerbPhrase.setNounPhrase(conflictNounPhrase);

		moveSentence.setVerbPhrase(causeVerbPhrase);

		sentences.add(moveSentence);
	}

	private static List<Sentence> buildMissingDefinitionDescription(
			GraphNodeDangerMissingDefinition missingDefinitionNode,
			GraphPath graphPath,
			Map<String, GraphNode> references) {
		final var sentences = new ArrayList<Sentence>();

		return sentences;
	}

	private static List<Sentence> buildMissingInheritedDefinitionDescription(
			GraphNodeDangerMissingInheritedDefinition missingInheritedDefinitionNode,
			GraphPath graphPath,
			Map<String, GraphNode> references) {
		final var sentences = new ArrayList<Sentence>();		
		return sentences;
	}

	private final GraphNodeDanger dangerNode;

	/**
	 * Initialises a new instance of {@link NLPGrammarDangerSentenceBuilder}.
	 * 
	 * @param dangerNode The danger node for which to generate sentences.
	 * @throws ArgumentNullException Thrown if dangerNode is null.
	 */
	public NLPGrammarDangerSentenceBuilder(final GraphNodeDanger dangerNode) throws ArgumentNullException {
		super();
		ArgumentGuard.requireNotNull(dangerNode, "dangerNode");
		this.dangerNode = dangerNode;
	}

	@Override
	public List<Sentence> build(final Map<String, GraphNode> references) {
		final var startNode =
				this.dangerNode.getGraph().getStart().orElseThrow(() -> new RefactoringMustContainStartNodeException());
		final var dangerPaths = startNode.findPaths(dangerNode, 100);
		if (dangerPaths.isEmpty()) {
			return Collections.unmodifiableList(List.of());
		}
		final var dangerPath = dangerPaths.get(0);
		final var dangerPathSegments = dangerPath.getSegments();
		final var dangerPathSegmentLast = dangerPathSegments.getLast();
		final var dangerNode = dangerPathSegmentLast.getNode();
		final List<Sentence> sentences = switch (dangerNode) {
			case GraphNodeDangerDoubleDefinition doubleDefinitionNode ->
				buildDoubleDefinitionDescription(doubleDefinitionNode, dangerPath, references);
			case GraphNodeDangerMissingDefinition missingDefinitionNode ->
				buildMissingDefinitionDescription(missingDefinitionNode, dangerPath, references);
			case GraphNodeDangerMissingInheritedDefinition missingInheritedDefinitionNode ->
				buildMissingInheritedDefinitionDescription(missingInheritedDefinitionNode, dangerPath, references);
			default -> new ArrayList<Sentence>();
		};
		return Collections.unmodifiableList(sentences);
	}
}
