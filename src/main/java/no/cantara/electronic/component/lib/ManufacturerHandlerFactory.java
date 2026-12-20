package no.cantara.electronic.component.lib;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Modifier;
import no.cantara.electronic.component.lib.manufacturers.*;
import java.util.*;

/**
 * Factory for creating and initializing manufacturer handlers.
 */
public class ManufacturerHandlerFactory {
    private static final Logger logger = LoggerFactory.getLogger(ManufacturerHandlerFactory.class);
    private static final String MANUFACTURERS_PACKAGE = "no.cantara.electronic.component.lib.manufacturers";
    // Use TreeSet with deterministic ordering by class name to ensure consistent iteration order
    private static final Set<ManufacturerHandler> handlers = new TreeSet<>(
            Comparator.comparing(h -> h.getClass().getName()));
    private static volatile boolean initialized = false;

    /**
     * Initialize all manufacturer handlers from the manufacturers package.
     */
    public static synchronized Set<ManufacturerHandler> initializeHandlers() {
        if (initialized) {
            return handlers;
        }

        try {
            logger.info("Initializing manufacturer handlers...");
            List<Class<?>> handlerClasses = findHandlerClasses();
            logger.info("Found {} handler classes", handlerClasses.size());

            PatternRegistry registry = new PatternRegistry();
            for (Class<?> handlerClass : handlerClasses) {
                try {
                    // Skip abstract classes and interfaces
                    if (Modifier.isAbstract(handlerClass.getModifiers()) ||
                            handlerClass.isInterface()) {
                        continue;
                    }

                    // Create instance if it implements ManufacturerHandler
                    if (ManufacturerHandler.class.isAssignableFrom(handlerClass)) {
                        ManufacturerHandler handler =
                                (ManufacturerHandler) handlerClass.getDeclaredConstructor().newInstance();
                        registry.registerPatternsFor(handlerClass);
                        handler.initializePatterns(registry);
                        handlers.add(handler);
                        logger.debug("Initialized handler: {}", handlerClass.getSimpleName());
                    }
                } catch (Exception e) {
                    logger.error("Error initializing handler: {}", handlerClass.getName(), e);
                }
            }

            if (handlers.isEmpty()) {
                throw new IllegalStateException("No manufacturer handlers could be initialised");
            }
            initialized = true;
            logger.info("Successfully initialized {} manufacturer handlers", handlers.size());
            return handlers;

        } catch (Exception e) {
            logger.error("Error initializing manufacturer handlers", e);
            throw new RuntimeException("Failed to initialize manufacturer handlers", e);
        }
    }

    /**
     * Explicit list of all concrete handler classes in the manufacturers package.
     * Handlers are no longer found by scanning the class path or a jar: scanning finds nothing in a
     * jlink runtime image ("jrt:" resources) and then silently yielded zero handlers. A test
     * (ManufacturerHandlerFactoryTest) checks that this list matches the classes actually present, so a
     * new handler that is not added here fails the build.
     */
    private static final List<Class<? extends ManufacturerHandler>> HANDLER_CLASSES = List.of(
            ABLICHandler.class,
            AbraconHandler.class,
            AirohaHandler.class,
            AKMHandler.class,
            AllegroHandler.class,
            AllianceMemoryHandler.class,
            AlphaOmegaHandler.class,
            AmphenolHandler.class,
            AMSHandler.class,
            AnalogDevicesHandler.class,
            ArteryHandler.class,
            ASMediaHandler.class,
            AtmelHandler.class,
            AVXHandler.class,
            BekenHandler.class,
            BoschHandler.class,
            BournsHandler.class,
            BroadcomHandler.class,
            ChilisinHandler.class,
            ChiponeHandler.class,
            CirrusLogicHandler.class,
            CMediaHandler.class,
            CoilcraftHandler.class,
            CosmoHandler.class,
            CreeHandler.class,
            CUIHandler.class,
            CyntecHandler.class,
            CypressHandler.class,
            DiodesIncHandler.class,
            ElnaHandler.class,
            EpsonHandler.class,
            ESMTHandler.class,
            EspressifHandler.class,
            ESSHandler.class,
            EverlightHandler.class,
            FairchildHandler.class,
            FTDIHandler.class,
            GenesysLogicHandler.class,
            GigaDeviceHandler.class,
            GoodArkHandler.class,
            HartingHandler.class,
            HiroseHandler.class,
            HoltekHandler.class,
            HoneywellHandler.class,
            InfineonHandler.class,
            InvSenseHandler.class,
            IQDHandler.class,
            IsocomHandler.class,
            ISSIHandler.class,
            JAEHandler.class,
            JinlingHandler.class,
            JMicronHandler.class,
            JSTHandler.class,
            KDSHandler.class,
            KemetHandler.class,
            KingbrightHandler.class,
            KyoceraHandler.class,
            LelonHandler.class,
            LGHandler.class,
            LittelfuseHandler.class,
            LogicICHandler.class,
            LumiledsHandler.class,
            MacroblockHandler.class,
            MacronixHandler.class,
            MaximHandler.class,
            MeanWellHandler.class,
            MelexisHandler.class,
            MicrochipHandler.class,
            MicronHandler.class,
            MillMaxHandler.class,
            MolexHandler.class,
            MPSHandler.class,
            MurataHandler.class,
            NDKHandler.class,
            NexteriaHandler.class,
            NichiconHandler.class,
            NipponChemiConHandler.class,
            NordicHandler.class,
            NovatekHandler.class,
            NuvotonHandler.class,
            NXPHandler.class,
            OmronHandler.class,
            OnSemiHandler.class,
            OSRAMHandler.class,
            PanasonicHandler.class,
            PanjitHandler.class,
            PhoenixContactHandler.class,
            PowerIntegrationsHandler.class,
            ProlificHandler.class,
            ProTekDevicesHandler.class,
            PulseElectronicsHandler.class,
            PuyaHandler.class,
            QorvoHandler.class,
            QualcommHandler.class,
            RaydiumHandler.class,
            RealtekHandler.class,
            RenesasHandler.class,
            RichtekHandler.class,
            RohmHandler.class,
            RubyconHandler.class,
            SamsungHandler.class,
            SamtecHandler.class,
            SemtechHandler.class,
            SensirionHandler.class,
            SeoulSemiHandler.class,
            SGMicroHandler.class,
            SilergyHandler.class,
            SiliconLabsHandler.class,
            SiTimeHandler.class,
            SitronixHandler.class,
            SkyworksHandler.class,
            SpansionHandler.class,
            STHandler.class,
            SullinsHandler.class,
            SumidaHandler.class,
            SunlordHandler.class,
            TDKHandler.class,
            TEHandler.class,
            TelinkHandler.class,
            ThreePeakHandler.class,
            TIHandler.class,
            TorexHandler.class,
            ToshibaHandler.class,
            TrinamicHandler.class,
            TXCHandler.class,
            UnknownHandler.class,
            ViaLabsHandler.class,
            VicorHandler.class,
            VikingTechHandler.class,
            VishayHandler.class,
            WCHHandler.class,
            WIMAHandler.class,
            WinbondHandler.class,
            WurthHandler.class,
            XMCHandler.class,
            YageoHandler.class,
            YangjieHandler.class
    );

    private static List<Class<?>> findHandlerClasses() {
        return new ArrayList<>(HANDLER_CLASSES);
    }

    /**
     * Get all initialized handlers.
     */
    public static Set<ManufacturerHandler> getHandlers() {
        if (!initialized) {
            initializeHandlers();
        }
        return Collections.unmodifiableSet(handlers);
    }
}