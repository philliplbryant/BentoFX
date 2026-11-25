/**
 * The entry points for saving and restoring BentoFX docking layouts.
 *
 * <p>{@link DockingLayoutPersistence#getDockingLayoutPersistenceProvider()} supplies the
 * {@code DockingLayoutPersistenceProvider} from which a {@link LayoutSaver} and
 * a {@link LayoutRestorer} can be acquired.</p>
 *
 * <p>The {@link LayoutRestorer} rebuilds a stored {@code LayoutState}
 * as a {@link DockingLayout} containing restored JavaFX controls. The
 * application must attach the controls to a {@code Scene} before the next
 * save.</p>
 *
 * <p>The {@link LayoutSaver} captures the layout on screen and stores its state,
 * which the types in the {@code state} package describe. Format and location
 * types are in the {@code codec} and {@code storage} packages. The provider
 * interfaces are in {@code provider}.</p>
 *
 * @author Phil Bryant
 */
package software.coley.bentofx.persistence.core.api;
