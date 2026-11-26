package software.coley.bentofx.persistence.core.api;

import software.coley.bentofx.persistence.core.api.provider.DockingLayoutPersistenceProvider;
import software.coley.bentofx.persistence.core.api.provider.LayoutCodecProvider;
import software.coley.bentofx.persistence.core.api.provider.LayoutStorageProvider;
import software.coley.bentofx.persistence.core.api.storage.LocalLayoutStorageDirectory;
import software.coley.bentofx.persistence.core.impl.provider.DefaultDockingLayoutPersistenceProvider;

import java.util.List;
import java.util.Objects;
import java.util.ServiceLoader;

/**
 * Entry point to the persistence API, which supplies the
 * {@link DockingLayoutPersistenceProvider} that creates {@link LayoutSaver}s
 * and {@link LayoutRestorer}s.
 *
 * {@snippet lang = java:
 * final DockingLayoutPersistenceProvider persistence = getDockingLayoutPersistenceProvider();
 *}
 *
 * <p>The directory that locally kept layouts are stored in is configured with
 * {@link LocalLayoutStorageDirectory}, before a provider is obtained.</p>
 *
 * @author Phil Bryant
 */
public final class DockingLayoutPersistence {

	private DockingLayoutPersistence() {
		throw new IllegalStateException("Utility class");
	}

	/**
	 * {@return the {@link DockingLayoutPersistenceProvider} implementation found
	 * on the module path.}
	 *
	 * <p>Call this once during start-up and hold the result. The method
	 * re-resolves on every call rather than caching so that an application
	 * that reconfigures its module layer or persistence setup after start-up
	 * sees the new provider on the next call.</p>
	 *
	 * @throws IllegalStateException when no implementation can be found, which
	 * means no persistence implementation is on the module path or the class
	 * path.
	 */
	public static DockingLayoutPersistenceProvider getDockingLayoutPersistenceProvider() {

		// Resolved against this class's own loader rather than the thread context
		// loader. The two are the same in an ordinary launch, but a container or
		// a nested module layer can leave the context loader pointing somewhere
		// that cannot see this module's services, which fails as "no
		// implementation found" and sends the reader looking in the wrong place.
		return ServiceLoader.load(
						DockingLayoutPersistenceProvider.class,
						DockingLayoutPersistence.class.getClassLoader()
				)
				.findFirst()
				.orElseThrow(() -> new IllegalStateException(
						"No DockingLayoutPersistenceProvider implementation was " +
								"found. Add a persistence implementation to the " +
								"module path or the class path."
				));
	}

	/**
	 * {@return a new {@link DockingLayoutPersistenceProvider} that selects its
	 * codec and storage from the specified providers.}
	 *
	 * <p>Codec and storage providers registered as services are not used. Only
	 * the specified providers are selected from, so they can be constructed
	 * with whatever configuration they need.</p>
	 *
	 * @param layoutCodecProviders the {@link LayoutCodecProvider}s to select a
	 * codec from.
	 * @param layoutStorageProviders the {@link LayoutStorageProvider}s to select
	 * a storage from.
	 *
	 * @throws NullPointerException if either list is {@code null} or holds a
	 * {@code null} element.
	 * @throws IllegalArgumentException if either list is empty.
	 */
	public static DockingLayoutPersistenceProvider getDockingLayoutPersistenceProvider(
			final List<LayoutCodecProvider> layoutCodecProviders,
			final List<LayoutStorageProvider> layoutStorageProviders
	) {
		requireNotEmpty(layoutCodecProviders, "layoutCodecProviders");
		requireNotEmpty(layoutStorageProviders, "layoutStorageProviders");

		return new DefaultDockingLayoutPersistenceProvider(
				layoutCodecProviders,
				layoutStorageProviders
		);
	}

	/**
	 * Checks that a list is neither {@code null} nor empty.
	 *
	 * @param list the list to check.
	 * @param parameterName the name of the parameter the list was passed as.
	 */
	private static void requireNotEmpty(
			final List<?> list,
			final String parameterName
	) {
		if (Objects.requireNonNull(list, parameterName).isEmpty()) {
			throw new IllegalArgumentException(parameterName + " must not be empty.");
		}
	}
}
