package nl.ou.refactoring.advice.eclipse.refactorings.methods;

import java.util.ArrayList;
import java.util.function.BiConsumer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.jdt.core.IMethod;
import org.eclipse.jdt.core.IType;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.api.code.AdviceApiCode;
import nl.ou.refactoring.advice.api.mechanics.AdviceApiMechanics;
import nl.ou.refactoring.advice.api.mechanics.GraphOperationMove;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.eclipse.refactorings.GraphChangedEvent;
import nl.ou.refactoring.advice.eclipse.refactorings.GraphNodeCodeAccessModifierAdapter;
import nl.ou.refactoring.advice.eclipse.refactorings.RefactoringInputsComposite;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddMethod;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveMethod;

/**
 * A composite for inputs of a Push Down Method refactoring.
 */
public final class PushDownMethodInputsComposite extends RefactoringInputsComposite<GraphOperationMove> {
	private static final Logger LOGGER = LogManager.getLogger(PushDownMethodInputsComposite.class);

	private static IType[] getAllDescendantsOfMethodDeclaringClass(IMethod selectedMethod, IProgressMonitor monitor) {
		final var result = new ArrayList<IType>();
		try {
			LOGGER.debug(
					"Finding descendants of declaring class '{}' of method '{}' to push down",
					selectedMethod.getDeclaringType().getFullyQualifiedName(),
					selectedMethod.getElementName());
			final var declaringClass = selectedMethod.getDeclaringType();
			final var hierarchy = declaringClass.newTypeHierarchy(monitor);
			final var allSubtypes = hierarchy.getAllSubtypes(declaringClass);
			for (final var subtype : allSubtypes) {
				result.add(subtype);
			}
		} catch (Exception ex) {
			LOGGER.error("Failed to scan all descendants of declaring class", ex);
			ex.printStackTrace();
		}
		return result.toArray(new IType[] {});
	}

	private final Label selectedMethodDeclaringClassNameLabelWidget;
	private final Label selectedMethodDeclaringClassValueLabelWidget;
	private final Label selectedMethodNameLabelWidget;
	private final Label selectedMethodNameValueLabelWidget;
	private final Combo targetClassComboWidget;

	private final Label targetClassLabelWidget;

	/**
	 * Initialises a new instance of {@link PushDownMethodInputsComposite}.
	 *
	 * @param parent              The parent composite.
	 * @param selectedMethod      The selected method for pushing down.
	 * @param graph               The Refactoring Advice Graph (RAG).
	 * @param dangersDelegate     A delegate method that inserts relevant danger
	 *                            nodes to the Refactoring Advice Graph (RAG).
	 * @param resolutionsDelegate A delegate method that inserts relevant resolution
	 *                            nodes to the Refactoring Advice Graph (RAG).
	 * @throws ArgumentNullException Thrown if parent, graph, dangersDelegate or
	 *                               resolutionsDelegate is null.
	 */
	public PushDownMethodInputsComposite(
			final Composite parent,
			final IMethod selectedMethod,
			final Graph graph,
			final BiConsumer<Graph, GraphOperationMove> dangersDelegate,
			final BiConsumer<Graph, GraphOperationMove> resolutionsDelegate) throws ArgumentNullException {
		super(parent, graph, dangersDelegate, resolutionsDelegate);

		final var selectedMethodName = selectedMethod.getElementName();
		final var selectedMethodDeclaringClass = selectedMethod.getDeclaringType();
		final var selectedMethodDeclaringClassFQName = selectedMethodDeclaringClass.getFullyQualifiedName();

		final var gridLayout = new GridLayout(2, false);
		gridLayout.marginWidth = 5;
		gridLayout.marginHeight = 5;
		this.setLayout(gridLayout);

		// Selected Method
		this.selectedMethodNameLabelWidget = new Label(this, SWT.NONE);
		this.selectedMethodNameLabelWidget.setText("Method to push down:");

		this.selectedMethodNameValueLabelWidget = new Label(this, SWT.NONE);
		this.selectedMethodNameValueLabelWidget.setText(selectedMethodName);

		// Source Class
		this.selectedMethodDeclaringClassNameLabelWidget = new Label(this, SWT.NONE);
		this.selectedMethodDeclaringClassNameLabelWidget.setText("Origin Class:");

		this.selectedMethodDeclaringClassValueLabelWidget = new Label(this, SWT.NONE);
		this.selectedMethodDeclaringClassValueLabelWidget.setText(selectedMethodDeclaringClassFQName);

		// Target Class
		this.targetClassLabelWidget = new Label(this, SWT.NONE);
		this.targetClassLabelWidget.setText("Class to push method down to:");

		this.targetClassComboWidget = new Combo(this, SWT.NONE);
		try {
			LOGGER.debug(
					"Finding implementing classes of class '{}' that declares method '{}'.",
					selectedMethodDeclaringClassFQName,
					selectedMethodName);
			final var descendingClasses =
					getAllDescendantsOfMethodDeclaringClass(selectedMethod, new NullProgressMonitor());
			for (final var descendingClass : descendingClasses) {
				this.targetClassComboWidget.add(descendingClass.getFullyQualifiedName());
			}
			// runnable will run in the wrong thread, it would need to be performed after an
			// appropriate event.
			// PlatformUI.getWorkbench().getProgressService().busyCursorWhile(runnable);
			/*
			 * If this takes a very long time use this
			 *
			 * final var shell =
			 * PlatformUI.getWorkbench().getModalDialogShellProvider().getShell(); final var
			 * progressMonitorDialog = new ProgressMonitorDialog(shell);
			 * progressMonitorDialog.run(true, true, runnable);
			 */
		} catch (Exception ex) {
			ex.printStackTrace();
			LOGGER.error("Failed to populate target class combo", ex);
		}
		this.targetClassComboWidget.addModifyListener((_) -> {
			try {
				final var targetClassFQName =
						this.targetClassComboWidget.getItem(this.targetClassComboWidget.getSelectionIndex());
				final var targetClass = selectedMethod.getJavaProject().findType(targetClassFQName);
				if (targetClass == null) {
					LOGGER.warn("Could not resolve class '{}' from project", targetClassFQName);
				}
				this.updateGraph(selectedMethod, targetClass, graph);
			} catch (Exception ex) {
				ex.printStackTrace();
				LOGGER.error(
						"Failed to update Refactoring Advice Graph after selecting a new target class to push method down to.",
						ex);
			}
		});
	}

	private void updateGraph(IMethod selectedMethod, IType targetClass, Graph graph) {
		try {
			final var graphClone = graph.clone(graph.getRefactoringName());

			// Get declaring Class
			final var declaringClass = selectedMethod.getDeclaringType();
			final var declaringClassFQName = declaringClass.getFullyQualifiedName();
			final var declaringClassNode =
					graphClone.getNode(declaringClassFQName, GraphNodeClass.class)
							.orElseThrow(
									() -> new RuntimeException(
											"Could not find class node '" + declaringClassFQName + "'"));

			// Get operation node from Code Context that represents the selected method.
			final var methodSelectedName = selectedMethod.getElementName();
			final var methodSelectedAccessModifier =
					GraphNodeCodeAccessModifierAdapter.getAccessModifier(selectedMethod);
			AdviceApiCode.computeMethodSpecification(
					graphClone,
					declaringClassFQName,
					methodSelectedName,
					new ArrayList<>(), // TODO method arguments
					methodSelectedAccessModifier);
			final var operationNodeSelected =
					declaringClassNode.getOperationNodes()
							.stream()
							.filter((on) -> on.getOperationName().equals(methodSelectedName))
							.findAny()
							.orElseThrow(
									() -> new RuntimeException(
											"Could not find method '" + methodSelectedName + "' associated with class '"
													+ declaringClassFQName + "'"));

			// Get target Class
			final var targetClassFQName = targetClass.getFullyQualifiedName();
			final var classNodeTarget =
					graphClone.getNode(targetClassFQName, GraphNodeClass.class)
							.orElseThrow(
									() -> new RuntimeException(
											"Could not find class node '" + targetClassFQName + "'"));

			// Get microstep nodes and associate them with the appropriate Code Context
			// nodes.
			final var microstepAddMethod =
					AdviceApiMechanics.getMicrostepSingle(graphClone, GraphNodeMicrostepAddMethod.class);
			final var operationNodeMoved = operationNodeSelected.clone(graphClone);
			microstepAddMethod.adds(operationNodeMoved);
			classNodeTarget.has(operationNodeMoved);
			final var microstepRemoveMethod =
					AdviceApiMechanics.getMicrostepSingle(graphClone, GraphNodeMicrostepRemoveMethod.class);
			microstepRemoveMethod.removes(operationNodeSelected);

			// Mechanic
			final var moveMechanic = new GraphOperationMove(operationNodeSelected, operationNodeMoved);

			// Insert relevant dangers.
			LOGGER.debug("Calling dangers delegate for inserting relevant danger nodes");
			this.dangersDelegate.accept(graphClone, moveMechanic);

			// Insert relevant resolutions.
			LOGGER.debug("Calling resolutions delegate for inserting relevant resolution nodes");
			this.resolutionsDelegate.accept(graphClone, moveMechanic);

			// Emit Graph Changed Event
			this.onGraphChanged(new GraphChangedEvent(graphClone));
		} catch (Exception ex) {
			ex.printStackTrace();
			LOGGER.error("Failed to update Refactoring Advice Graph", ex);
		}
	}
}