package nl.ou.refactoring.advice.nlp.grammar;

import java.util.HashMap;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nlp.NLPException;
import nl.ou.refactoring.advice.nlp.NLPProcessor;
import nl.ou.refactoring.advice.nlp.NLPResult;
import nl.ou.refactoring.advice.nlp.grammar.dangers.NLPGrammarDangerSentenceBuilder;
import nl.ou.refactoring.advice.nlp.languages.NLPLanguage;
import nl.ou.refactoring.advice.nodes.GraphNode;
import nl.ou.refactoring.advice.validation.GraphValidationException;

/**
 * A Natural Language Processing provider that arrange text into natural
 * language grammar based on nodes visited in a Refactoring Advice Graph.
 */
public final class NLPGrammarProcessor extends NLPProcessor {
	private final NLPLanguage language;

	/**
	 * Initialises a new instance of {@link NLPGrammarProcessor}.
	 * 
	 * @param language The language that visits the grammar and follows its rules to
	 *                 generate {@link NLPResult}.
	 * @throws ArgumentNullException Thrown if language is null.
	 */
	public NLPGrammarProcessor(NLPLanguage language) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(language, "language");
		this.language = language;
	}

	@Override
	public NLPResult process(Graph graph) throws ArgumentNullException, GraphValidationException, NLPException {
		ArgumentGuard.requireNotNull(graph, "graph");

		final var references = new HashMap<String, GraphNode>();
		var result = new NLPResult("", references);

		final var dangerNodes = graph.getDangers();
		for (final var dangerNode : dangerNodes) {
			// Dangers
			result =
					new NLPGrammarDangerSentenceBuilder(dangerNode).build(references)
							.stream()
							.map(this.language::visit)
							.reduce(result, NLPResult::merge);

			// Remedies
			// TODO remedy paths
		}

		return result;
	}

	/**
	 * Gets the {@link NLPLanguage} that visits the grammar and follows its rules to
	 * generate {@link NLPResult}.
	 * 
	 * @return The {@link NLPLanguage} that visits the grammar and follows its rules
	 *         to generate {@link NLPResult}.
	 */
	public NLPLanguage getLanguage() {
		return this.language;
	}

	@Override
	public String toString() {
		return String.format("Grammar_%s", this.language.toString());
	}
}