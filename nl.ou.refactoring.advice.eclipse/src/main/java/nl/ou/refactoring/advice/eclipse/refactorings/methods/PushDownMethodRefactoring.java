package nl.ou.refactoring.advice.eclipse.refactorings.methods;

import java.util.function.BiConsumer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.jdt.core.IMethod;
import org.eclipse.swt.widgets.Composite;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.GraphTemplates;
import nl.ou.refactoring.advice.api.mechanics.GraphOperationMove;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.eclipse.refactorings.Refactoring;
import nl.ou.refactoring.advice.eclipse.refactorings.RefactoringInputsComposite;
import nl.ou.refactoring.advice.io.GraphReaderException;

/**
 * Represents a Push Down Method refactoring.
 */
public final class PushDownMethodRefactoring extends Refactoring<GraphOperationMove> {
	private static final Logger LOGGER = LogManager.getLogger(PushDownMethodRefactoring.class);

	/**
	 * Initialises a new instance of {@link PushDownMethodRefactoring}.
	 * 
	 * @param selectedMethod      The method to push down.
	 * @param dangersDelegate     A delegate method that inserts the relevant danger
	 *                            nodes in the Refactoring Advice Graph (RAG).
	 * @param resolutionsDelegate A delegate method that inserts the relevant danger
	 *                            nodes in the Refactoring Advice Graph (RAG).
	 * @throws ArgumentNullException Thrown if method is null.
	 * @throws GraphReaderException  Thrown if the refactoring template could not be
	 *                               loaded.
	 */
	public PushDownMethodRefactoring(
			final IMethod selectedMethod,
			final BiConsumer<Graph, GraphOperationMove> dangersDelegate,
			final BiConsumer<Graph, GraphOperationMove> resolutionsDelegate)
			throws ArgumentNullException, GraphReaderException {
		super(GraphTemplates.pushDownMethod(), selectedMethod, dangersDelegate, resolutionsDelegate);
	}

	@Override
	public RefactoringInputsComposite<GraphOperationMove> createComposite(Composite parent)
			throws ArgumentNullException {
		ArgumentGuard.requireNotNull(parent, "parent");
		LOGGER.trace("Creating Push Down Method refactoring inputs composite");
		return new PushDownMethodInputsComposite(
				parent,
				(IMethod) this.getSelectedElement(),
				this.getGraph(),
				this.dangersDelegate,
				this.resolutionsDelegate);
	}
}