package nl.ou.refactoring.advice.api.text;

import java.net.URI;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Element;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.api.AdviceApiWorkflowExportFailedException;
import nl.ou.refactoring.advice.api.diagrams.AdviceApiDiagrams;
import nl.ou.refactoring.advice.io.html.GraphHtmlWriterSettings;
import nl.ou.refactoring.advice.io.html.text.GraphHtmlTextWriter;
import nl.ou.refactoring.advice.nlp.grammar.NLPGrammarProcessor;
import nl.ou.refactoring.advice.nlp.languages.englishGreatBritain.NLPLanguageEnglishGreatBritain;

/**
 * Features for generating text from a Refactoring Advice Graph (RAG).
 */
public final class AdviceApiText {
	/**
	 * Logs messages for debugging and troubleshooting.
	 */
	private static final Logger LOGGER = LogManager.getLogger(AdviceApiText.class);

	/**
	 * A singleton instance of {@link AdviceApiText}.
	 */
	public static final AdviceApiText INSTANCE = new AdviceApiText();

	/**
	 * Initialises a new instance of {@link AdviceApiText}. This is a singleton
	 * class, so only call this constructor for the singleton instance.
	 */
	private AdviceApiText() {
		// NOOP
	}

	/**
	 * Appends a refactoring advice text in HTML format to a specified HTML
	 * container element.
	 * 
	 * @param graph             The Refactoring Advice Graph (RAG).
	 * @param containerElement  The HTML container element to append the advice text
	 *                          to.
	 * @param resourceUriPrefix The URI prefix for resources to refer to from links
	 *                          in the HTML output; resources such as source code
	 *                          files.
	 * @throws AdviceApiWorkflowExportFailedException Thrown if the HTML export
	 *                                                failed.
	 */
	public static void appendAdviceTextToHtml(
			final Graph graph,
			final Element containerElement,
			final URI resourceUriPrefix) throws AdviceApiWorkflowExportFailedException {
		try {
			LOGGER.debug(
					"Generating refactoring advice text in HTML format and appending the result to the specified container element");
			final var nlpLanguage = NLPLanguageEnglishGreatBritain.INSTANCE;
			final var nlpGrammarProcessor = new NLPGrammarProcessor(nlpLanguage);

			final var graphHtmlTextWriter =
					new GraphHtmlTextWriter(
							new GraphHtmlWriterSettings(resourceUriPrefix),
							containerElement,
							nlpGrammarProcessor);
			graphHtmlTextWriter.write(graph);
		} catch (Exception ex) {
			ex.printStackTrace();
			throw new AdviceApiWorkflowExportFailedException(graph, ex);
		}
	}

	/**
	 * Generates the refactoring advice text in HTML format. Requires the HTML
	 * container element for determining the owner HTML document.
	 * 
	 * @param graph             The Refactoring Advice Graph (RAG).
	 * @param containerElement  The HTML container element to append the advice text
	 *                          to.
	 * @param resourceUriPrefix The URI prefix for resources to refer to from links
	 *                          in the HTML output; resources such as source code
	 *                          files.
	 * @return The HTML element that contains the refactoring advice text in HTML
	 *         format.
	 * @throws AdviceApiWorkflowExportFailedException Thrown if the HTML export
	 *                                                failed.
	 */
	public static Element generateHtml(final Graph graph, final Element containerElement, final URI resourceUriPrefix)
			throws AdviceApiWorkflowExportFailedException {
		try {
			LOGGER.debug("Generating refactoring advice text in HTML format.");
			final var htmlDocument = containerElement.getOwnerDocument();

			final var classDiagramSection = htmlDocument.createElement("section");
			AdviceApiDiagrams.appendClassDiagramToHtml(graph, classDiagramSection);
			containerElement.appendChild(classDiagramSection);

			final var adviceTextSection = htmlDocument.createElement("section");
			appendAdviceTextToHtml(graph, adviceTextSection, resourceUriPrefix);
			containerElement.appendChild(adviceTextSection);

			return containerElement;
		} catch (Exception ex) {
			ex.printStackTrace();
			throw new AdviceApiWorkflowExportFailedException(graph, ex);
		}
	}
}
