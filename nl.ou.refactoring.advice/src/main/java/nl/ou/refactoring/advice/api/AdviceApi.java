package nl.ou.refactoring.advice.api;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.GraphTemplates;
import nl.ou.refactoring.advice.api.code.AdviceApiCode;
import nl.ou.refactoring.advice.api.diagrams.AdviceApiDiagrams;
import nl.ou.refactoring.advice.api.mechanics.AdviceApiMechanics;
import nl.ou.refactoring.advice.api.text.AdviceApiText;
import nl.ou.refactoring.advice.contracts.ArgumentEmptyException;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;

/**
 * An Application Programming Interface (API) for generating refactoring advice
 * using knowledge graphs.
 */
public final class AdviceApi {
	/**
	 * Logs messages for debugging and troubleshooting.
	 */
	private static final Logger LOGGER = LogManager.getLogger(AdviceApi.class);

	/**
	 * Features for managing the Code Context subgraph in a Refactoring Advice Graph
	 * (RAG).
	 */
	public static final AdviceApiCode Code = AdviceApiCode.INSTANCE;

	/**
	 * Features for generating diagrams from a Refactoring Advice Graph (RAG).
	 */
	public static final AdviceApiDiagrams Diagrams = AdviceApiDiagrams.INSTANCE;

	/**
	 * Features for generating text from a Refactoring Advice Graph (RAG).
	 */
	public static final AdviceApiText Text = AdviceApiText.INSTANCE;

	/**
	 * Features for handling the mechanics of a refactoring in a Refactoring Advice
	 * Graph (RAG).
	 */
	public static final AdviceApiMechanics Mechanics = AdviceApiMechanics.INSTANCE;

	/**
	 * Initialises a new instance of {@link AdviceApi}. This is a static class, so
	 * do not call this constructor.
	 */
	private AdviceApi() {
		// NOOP
	}

	/**
	 * Creates an empty Refactoring Advice Graph (RAG) with the specified
	 * refactoring name.
	 *
	 * @param refactoringName The refactoring name.
	 * @return An empty Refactoring Advice Graph (RAG) with the specified
	 *         refactoring name.
	 * @throws ArgumentNullException  Thrown if refactoringName is null.
	 * @throws ArgumentEmptyException Thrown if refactoringName is an empty string
	 *                                or contains only white spaces.
	 */
	public static Graph createRefactoringGraph(String refactoringName)
			throws ArgumentNullException, ArgumentEmptyException {
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(refactoringName, "refactoringName");
		LOGGER.debug("Creating Refactoring Advice Graph (RAG) for refactoring '{}'", refactoringName);
		return new Graph(refactoringName);
	}

	/**
	 * Creates a Refactoring Advice Graph (RAG) from a refactoring template.
	 *
	 * @param template The {@link RefactoringTemplateIdentifier} for which to get a
	 *                 Refactoring Advice Graph (RAG).
	 * @return A Refactoring Advice Graph (RAG) template for the specified
	 *         refactoring template.
	 * @throws ArgumentNullException                 Thrown if template is null.
	 * @throws RefactoringTemplateUndefinedException Thrown if the template is
	 *                                               undefined.
	 */
	public static Graph createRefactoringGraphByTemplate(RefactoringTemplateIdentifier template)
			throws ArgumentNullException, RefactoringTemplateUndefinedException {
		ArgumentGuard.requireNotNull(template, "template");
		LOGGER.debug("Retrieving Refactoring Advice Graph (RAG) template '{}'", template.toString());
		return switch (template) {
			case RefactoringTemplateIdentifier.MOVE_FIELD -> GraphTemplates.moveField();
			case RefactoringTemplateIdentifier.MOVE_METHOD -> GraphTemplates.moveMethod();
			case RefactoringTemplateIdentifier.RENAME_FIELD -> GraphTemplates.renameField();
			case RefactoringTemplateIdentifier.RENAME_METHOD -> GraphTemplates.renameMethod();
			default -> throw new RefactoringTemplateUndefinedException(template);
		};
	}
}
