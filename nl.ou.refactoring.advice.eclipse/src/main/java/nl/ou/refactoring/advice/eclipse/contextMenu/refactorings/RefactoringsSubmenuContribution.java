package nl.ou.refactoring.advice.eclipse.contextMenu.refactorings;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.core.runtime.IAdaptable;
import org.eclipse.jdt.core.ICompilationUnit;
import org.eclipse.jdt.core.IField;
import org.eclipse.jdt.core.IJavaElement;
import org.eclipse.jdt.core.ILocalVariable;
import org.eclipse.jdt.core.IMethod;
import org.eclipse.jdt.core.IPackageFragment;
import org.eclipse.jdt.core.IType;
import org.eclipse.jdt.core.ITypeRoot;
import org.eclipse.jdt.core.JavaModelException;
import org.eclipse.jdt.ui.JavaUI;
import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.ActionContributionItem;
import org.eclipse.jface.action.IContributionItem;
import org.eclipse.jface.action.Separator;
import org.eclipse.jface.text.ITextSelection;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.actions.CompoundContributionItem;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.api.mechanics.GraphOperationMove;
import nl.ou.refactoring.advice.api.mechanics.GraphOperationRename;
import nl.ou.refactoring.advice.eclipse.refactorings.Refactoring;
import nl.ou.refactoring.advice.eclipse.refactorings.RefactoringAdviceView;
import nl.ou.refactoring.advice.eclipse.refactorings.methods.PullUpMethodRefactoring;
import nl.ou.refactoring.advice.eclipse.refactorings.methods.PushDownMethodRefactoring;
import nl.ou.refactoring.advice.eclipse.refactorings.methods.RenameMethodRefactoring;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.validation.GraphNodeDangerDoubleDefinitionPresentWhenRequiredValidator;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.validation.GraphNodeDangerMissingDefinitionPresentWhenRequiredValidator;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.validation.GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidator;
import nl.ou.refactoring.advice.validation.GraphValidationEngine;
import nl.ou.refactoring.advice.validation.GraphValidationFixableResult;
import nl.ou.refd.locations.graph.ProgramLocation;
import nl.ou.refd.locations.specifications.ClassSpecification;
import nl.ou.refd.locations.specifications.LocationSpecification.AccessModifier;
import nl.ou.refd.locations.specifications.MethodSpecification;
import nl.ou.refd.locations.specifications.ParameterSpecification;
import nl.ou.refra.advising.Advice;
import nl.ou.refra.advising.AdvisorListener;
import nl.ou.refra.analysis.Danger;
import nl.ou.refra.plugin.Activator;
import nl.ou.refra.refactorings.PullUpMethod;

/**
 * Dynamically creates menu items for the "Refactoring Advice" sub-menu. This
 * contribution appears in the context menus of both the Package Explorer and
 * the Java Editor, providing refactoring advice options for the selected or
 * right-clicked Java element.
 */
public final class RefactoringsSubmenuContribution extends CompoundContributionItem {
	private static final Logger LOGGER = LogManager.getLogger(RefactoringsSubmenuContribution.class);

	/**
	 * Initialises a new instance of {@link RefactoringsSubmenuContribution}.
	 */
	public RefactoringsSubmenuContribution() {
		super();
	}

	/**
	 * Initialises a new instance of {@link RefactoringsSubmenuContribution}.
	 * 
	 * @param id The identifier of the contribution.
	 */
	public RefactoringsSubmenuContribution(String id) {
		super(id);
	}

	@Override
	public boolean isDynamic() {
		return true;
	}

	@Override
	protected IContributionItem[] getContributionItems() {
		final var element = getCurrentElement();
		if (element == null) {
			return new IContributionItem[0];
		}

		try {
			return this.createItemsForElement(element);
		} catch (JavaModelException ex) {
			ex.printStackTrace();
			return new IContributionItem[0];
		}
	}

	/**
	 * Gets the current Java element from either the selection or the active editor.
	 * For Package Explorer: gets the selected Java element. For Java Editor: gets
	 * the Java element at cursor position or from the selection.
	 * 
	 * @return the current Java element, or null if none can be determined.
	 */
	private IJavaElement getCurrentElement() {
		// First try to get the element from the selection.
		final var window = PlatformUI.getWorkbench().getActiveWorkbenchWindow();
		if (window == null)
			return null;

		// Try selection-based approach first.
		final ISelection selection = window.getSelectionService().getSelection();
		if (selection != null && !selection.isEmpty()) {
			final var element = this.getElementFromSelection(selection);
			if (element != null) {
				return element;
			}
		}

		// If no element found from selection, try to get it from the active editor.
		final var page = window.getActivePage();
		if (page != null) {
			final var editor = page.getActiveEditor();
			if (editor != null) {
				return this.getElementFromEditor(editor);
			}
		}

		return null;
	}

	/**
	 * Extracts a Java element from a structured or text selection.
	 * 
	 * @param selection The current selection.
	 * @return The Java Element, or null if not applicable.
	 */
	private IJavaElement getElementFromSelection(ISelection selection) {
		if (selection instanceof IStructuredSelection) {
			final var first = ((IStructuredSelection) selection).getFirstElement();
			if (first instanceof IJavaElement)
				return (IJavaElement) first;
			if (first instanceof IAdaptable) {
				final var adapted = ((IAdaptable) first).getAdapter(IJavaElement.class);
				if (adapted instanceof IJavaElement)
					return (IJavaElement) adapted;
			}
		} else if (selection instanceof ITextSelection) {
			// For text selections in the Java Editor, try to get the element at the offset.
			final var textSelection = (ITextSelection) selection;
			final var window = PlatformUI.getWorkbench().getActiveWorkbenchWindow();
			if (window != null) {
				final var page = window.getActivePage();
				if (page != null) {
					final var editor = page.getActiveEditor();
					if (editor != null) {
						return this.getElementAtOffset(editor, textSelection.getOffset());
					}
				}
			}
		}
		return null;
	}

	/**
	 * Gets the Java element from the active editor at a specific offset.
	 * 
	 * @param editor The active editor.
	 * @return The Java element at cursor position, or null.
	 */
	private IJavaElement getElementFromEditor(IEditorPart editor) {
		// Try to get selection provider from the editor (works for text editors).
		if (editor instanceof ISelectionProvider) {
			final var selectionProvider = (ISelectionProvider) editor;
			final var editorSelection = selectionProvider.getSelection();
			if (editorSelection instanceof ITextSelection) {
				final var textSelection = (ITextSelection) editorSelection;
				return this.getElementAtOffset(editor, textSelection.getOffset());
			}
		}
		return null;
	}

	/**
	 * Gets the Java element at a specific offset within an editor.
	 * 
	 * @param editor The editor.
	 * @param offset The character offset.
	 * @return The Java Element at the offset, or null.
	 */
	private IJavaElement getElementAtOffset(IEditorPart editor, int offset) {
		try {
			// Try to get the Java Element from the editor input.
			final var element = JavaUI.getEditorInputJavaElement(editor.getEditorInput());
			if (element instanceof ITypeRoot) {
				final var root = (ITypeRoot) element;
				final var elements = root.codeSelect(offset, 0);
				if (elements != null && elements.length > 0) {
					return elements[0];
				}
				// Fallback: try to get the element at the offset directly.
				if (element instanceof ICompilationUnit) {
					return ((ICompilationUnit) element).getElementAt(offset);
				}
			}
			return element;
		} catch (Exception e) {
			// Log or ignore; return null to hide the menu.
			System.err.println("Error getting Java element at offset: " + e.getMessage());
			e.printStackTrace();
		}
		return null;
	}

	private IContributionItem[] createItemsForElement(IJavaElement element) throws JavaModelException {
		final var items = new java.util.ArrayList<>();

		if (element instanceof IType) {
			items.add(this.createItem("Rename Class", null));
		} else if (element instanceof IMethod) {
			final var method = (IMethod) element;
			final var methodIsConstructor = method.isConstructor();
			if (!methodIsConstructor) {
				try {
					items.add(this.createItem("Move Method", null));
				} catch (Exception ex) {
					ex.printStackTrace();
					LOGGER.error("Failed to create menu option 'Move Method'", ex);
				}
				try {
					final BiConsumer<Graph, GraphOperationMove> dangersDelegate = (_, _) -> {

					};
					final BiConsumer<Graph, GraphOperationMove> resolutionsDelegate = (_, _) -> {

					};
					items.add(
							this.createItem(
									"Pull Up Method",
									new PullUpMethodRefactoring(method, dangersDelegate, resolutionsDelegate)));
				} catch (Exception ex) {
					ex.printStackTrace();
					LOGGER.error("Failed to create menu option 'Pull Up Method'", ex);
				}
				try {
					final BiConsumer<Graph, GraphOperationMove> dangersDelegate = (graph, move) -> {
						// Validate graph and supplement missing danger nodes where possible.
						final var validationEngine = new GraphValidationEngine();
						validationEngine
								.addValidator(GraphNodeDangerDoubleDefinitionPresentWhenRequiredValidator.INSTANCE);
						validationEngine.addValidator(
								GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidator.INSTANCE);
						final var validationResults = validationEngine.validate(graph);
						for (final var validationResult : validationResults) {
							if (!validationResult.getIsValid()
									&& validationResult instanceof GraphValidationFixableResult) {
								// Graph should already be a clone.
								((GraphValidationFixableResult) validationResult).fix(false);
							}
						}

						// Get advice from ReFRA.
						/*
						final var methodName = "";
						final var parameterList = new ArrayList<ParameterSpecification>();
						final var accessModifier = AccessModifier.PUBLIC;
						final var methodSpecification = new MethodSpecification(methodName, parameterList, accessModifier, );
						final var classDestinationSpecification =
								new ClassSpecification(id, null, null);
						final var pullUpMethodRefactoring =
								new PullUpMethod(methodSpecification, classDestinationSpecification);
						final var refraAdvisorService = Activator.getAdvisorService();
						refraAdvisorService.register((advisor) -> {
							advisor.addAdvisorListener(new AdvisorListener() {
								@Override
								public void onDangersChanged(List<Danger> dangers) {
									for (final var danger : dangers) {
										advisor.adviseDanger(danger);
									}
								}

								@Override
								public void onAdviceChanged(Advice advice) {
									final var remedialOptions = advice.getRemedialOptions();
								}
							});
						});
						refraAdvisorService.start(pullUpMethodRefactoring, selectedMethod.getJavaProject());
						*/
					};
					final BiConsumer<Graph, GraphOperationMove> resolutionsDelegate = (_, _) -> {

					};
					items.add(
							this.createItem(
									"Push Down Method",
									new PushDownMethodRefactoring(method, dangersDelegate, resolutionsDelegate)));
				} catch (Exception ex) {
					ex.printStackTrace();
					LOGGER.error("Failed to create menu option 'Push Down Method'", ex);
				}
				try {
					final BiConsumer<Graph, GraphOperationRename> dangersDelegate = (graph, _) -> {
						// Validate graph and supplement missing danger nodes where possible.
						final var validationEngine = new GraphValidationEngine();
						validationEngine
								.addValidator(GraphNodeDangerDoubleDefinitionPresentWhenRequiredValidator.INSTANCE);
						validationEngine
								.addValidator(GraphNodeDangerMissingDefinitionPresentWhenRequiredValidator.INSTANCE);
						final var validationResults = validationEngine.validate(graph);
						for (final var validationResult : validationResults) {
							if (!validationResult.getIsValid()
									&& validationResult instanceof GraphValidationFixableResult) {
								// Graph should already be a clone.
								((GraphValidationFixableResult) validationResult).fix(false);
							}
						}
					};
					final BiConsumer<Graph, GraphOperationRename> resolutionsDelegate = (_, _) -> {

					};
					items.add(
							this.createItem(
									"Rename Method",
									new RenameMethodRefactoring(method, dangersDelegate, resolutionsDelegate)));
				} catch (Exception ex) {
					ex.printStackTrace();
					LOGGER.error("Failed to create menu option 'Rename Method'", ex);
				}
			}
		} else if (element instanceof IField) {
			items.add(this.createItem("Rename Field", null));
		} else if (element instanceof ILocalVariable) {
			final var localVariable = (ILocalVariable) element;
			if (localVariable.isParameter()) {
				items.add(this.createItem("Rename Parameter", null));
			} else {
				items.add(this.createItem("Rename Local Variable", null));
			}
		} else if (element instanceof ICompilationUnit) {
			items.add(this.createItem("Compilation Unit", null));
		} else if (element instanceof IPackageFragment) {
			items.add(this.createItem("Rename Package", null));
		} else {
			items.add(this.createItem("Unknown", null));
		}

		items.add(new Separator());
		// items.add(this.createItem("Show Refactoring Graph", "showRefactoringGraph",
		// element));

		return items.toArray(new IContributionItem[0]);
	}

	private IContributionItem createItem(String text, Refactoring<?> refactoring) {
		final var action = new Action(text) {
			@Override
			public void run() {
				final var parent = PlatformUI.getWorkbench().getModalDialogShellProvider().getShell();
				new RefactoringAdviceView(parent, refactoring).show();
			}
		};
		return new ActionContributionItem(action);
	}
}
