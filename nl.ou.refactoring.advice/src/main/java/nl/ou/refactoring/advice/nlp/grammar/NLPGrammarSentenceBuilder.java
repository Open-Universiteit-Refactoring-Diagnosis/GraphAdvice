package nl.ou.refactoring.advice.nlp.grammar;

import java.util.List;
import java.util.Map;

import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nodes.GraphNode;

/**
 * Builds sentences from Refactoring Advice Graph (RAG) paths.
 */
public abstract class NLPGrammarSentenceBuilder {
	/**
	 * Builds sentences for a danger description.
	 * 
	 * @param references References to nodes in the Refactoring Advice Graph (RAG)
	 *                   and their textual representation.
	 * @return A list of {@link Sentence} with the generated danger description.
	 * @throws ArgumentNullException Thrown if references is null.
	 */
	public abstract List<Sentence> build(final Map<String, GraphNode> references) throws ArgumentNullException;

	/**
	 * Initialises a new instance of {@link NLPGrammarSentenceBuilder}.
	 */
	protected NLPGrammarSentenceBuilder() {
		// NOOP
	}
}
