package anon.def9a2a4.blockships;

import anon.def9a2a4.blockships.blockconfig.BlockConfigManager;
import anon.def9a2a4.blockships.customships.ShipWheelData;
import anon.def9a2a4.blockships.customships.ShipWheelManager;
import anon.def9a2a4.blockships.ship.ShipCollisionCoordinator;
import anon.def9a2a4.blockships.ship.ShipInstance;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Shulker;
import org.bukkit.util.Vector;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BlockShipsPlugin extends JavaPlugin {

    private DisplayShip displayShip;
    private ShipSteeringListener steeringListener;
    private ShipWheelManager shipWheelManager;
    private SpecialDrownedListener specialDrownedListener;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        // Check for config mismatches
        ConfigValidator.checkConfigMismatches(this);

        // Load global physics config
        ShipInstance.loadGlobalPhysicsConfig(this);

        // Initialize block configuration manager
        BlockConfigManager.initialize(this);
        BlockConfigManager.getInstance().loadConfig();

        // Check for ProtocolLib for WASD input detection
        if (Bukkit.getPluginManager().getPlugin("ProtocolLib") == null) {
            getLogger().warning("==================================================");
            getLogger().warning("ProtocolLib не найден. WASD-управление кораблями не будет работать.");
            getLogger().warning("Скачай ProtocolLib: https://www.spigotmc.org/resources/protocollib.1997/");
            getLogger().warning("Плагин загрузится, но управляемый полет/ход будет недоступен.");
            getLogger().warning("==================================================");
        } else {
            // Initialize steering listener (ProtocolLib WASD detection)
            steeringListener = new ShipSteeringListener(this);
        }

        // Initialize ship-to-ship collision coordinator
        boolean shipCollisionEnabled = getConfig().getBoolean("collision.ship-to-ship-enabled", true);
        int shipCollisionMaxCollisions = getConfig().getInt("collision.ship-to-ship-max-collisions", 20);
        ShipCollisionCoordinator.init(this, shipCollisionEnabled, shipCollisionMaxCollisions);

        // Initialize and register DisplayShip
        displayShip = new DisplayShip(this);
        displayShip.initialize();
        Bukkit.getPluginManager().registerEvents(displayShip, this);

        // Initialize ShipWheelManager for custom block ships and load saved wheels
        shipWheelManager = new ShipWheelManager(this);
        shipWheelManager.loadAll();

        // Initialize special drowned listener (spawns drowned holding ship wheels)
        specialDrownedListener = new SpecialDrownedListener(this);
        if (specialDrownedListener.isEnabled()) {
            Bukkit.getPluginManager().registerEvents(specialDrownedListener, this);
            getLogger().info("Редкие утопленники со штурвалами включены.");
        }

        getLogger().info("BlockShipsRU enabled. Modified local fork based on BlockShips by def9a2a4.");
    }

    @Override
    public void onDisable() {
        // Shutdown ship-to-ship collision coordinator
        ShipCollisionCoordinator.shutdown();

        // Save ship wheels before shutdown
        if (shipWheelManager != null) {
            shipWheelManager.saveAll();
        }
        if (displayShip != null) {
            displayShip.shutdown();
        }
        getLogger().info("BlockShipsRU disabled.");
    }

    public DisplayShip getDisplayShip() {
        return displayShip;
    }

    public ShipWheelManager getShipWheelManager() {
        return shipWheelManager;
    }

    private boolean isPrefabShipType(String shipType) {
        return getConfig().contains("ships." + shipType + ".model-path");
    }

    private String getGiveItemDisplayName(String itemType) {
        return switch (itemType) {
            case "ship_wheel" -> "штурвал корабля";
            case "custom" -> "кастомный корабль из блоков";
            case "smallship" -> "малый корабль";
            case "bigship" -> "большой корабль";
            case "smallairship" -> "малый дирижабль";
            default -> itemType;
        };
    }

    private List<String> getGiveItemTypes() {
        List<String> types = new ArrayList<>();
        types.add("ship_wheel");
        types.add("custom");

        var shipsSection = getConfig().getConfigurationSection("ships");
        if (shipsSection != null) {
            for (String shipType : shipsSection.getKeys(false)) {
                if (isPrefabShipType(shipType)) {
                    types.add(shipType);
                }
            }
        }
        return types;
    }

    private void sendGiveUsage(CommandSender sender) {
        sender.sendMessage("Использование: /blockships give <item>");
        sender.sendMessage("Доступные предметы:");
        for (String type : getGiveItemTypes()) {
            sender.sendMessage("  - " + type + " §7(" + getGiveItemDisplayName(type) + ")");
        }
        sender.sendMessage("§7custom выдаёт штурвал для корабля, который ты строишь из блоков.");
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6=== BlockShipsRU v" + getDescription().getVersion() + " ===");
        sender.sendMessage("§e/blockships help §7- помощь и список команд");
        sender.sendMessage("§e/blockships info §7- статистика кораблей и штурвалов");
        sender.sendMessage("§e/blockships dismount §7- слезть с корабля");
        sender.sendMessage("§e/blockships highlightseats §7- подсветить сиденья корабля, на который смотришь");
        sender.sendMessage("§e/blockships highlightcolliders §7- включить/выключить подсветку коллизий");
        if (sender.hasPermission("blockships.reload")) {
            sender.sendMessage("§e/blockships reload §7- перезагрузить конфигурацию");
        }
        if (sender.hasPermission("blockships.give")) {
            sender.sendMessage("§e/blockships give <item> §7- выдать штурвал или набор корабля");
            sender.sendMessage("§e/blockships spawndrowned §7- призвать редкого утопленника со штурвалом");
        }
        if (sender.hasPermission("blockships.recipes")) {
            sender.sendMessage("§e/blockships recipes [player] §7- открыть рецепты BlockShipsRU");
        }
        if (sender.hasPermission("blockships.admin")) {
            sender.sendMessage("§e/blockships forcedisassembleall §7- принудительно разобрать все корабли §c§l[ОПАСНО]");
            sender.sendMessage("§e/blockships killentities §7- удалить все сущности BlockShipsRU §c§l[ОПАСНО]");
        }
        sender.sendMessage("§7Это локальная версия BlockShipsRU на базе BlockShips. Оригинал: §bhttps://github.com/def9a2a4/BlockShips");
    }

    /**
     * Finds the ship the player is currently looking at via raycasting.
     * @param player The player
     * @return The ShipInstance being looked at, or null if none found
     */
    private ShipInstance findLookedAtShip(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection();

        // Check entities along the ray (up to 50 blocks)
        for (double d = 0; d <= 50; d += 0.5) {
            Location check = eye.clone().add(direction.clone().multiply(d));

            for (Entity e : check.getWorld().getNearbyEntities(check, 1, 1, 1)) {
                if (!(e instanceof Shulker shulker)) continue;

                java.util.UUID shipId = ShipTags.extractShipId(shulker.getScoreboardTags());
                if (shipId != null) {
                    return ShipRegistry.byId(shipId);
                }
            }
        }
        return null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("blockships")) {
            // Warn if ProtocolLib is missing
            if (steeringListener == null) {
                sender.sendMessage("");
                sender.sendMessage("§c§lВнимание: ProtocolLib не найден.");
                sender.sendMessage("§cWASD-управление кораблями без него не работает.");
                sender.sendMessage("§7Скачать: §bhttps://www.spigotmc.org/resources/protocollib.1997/");
                sender.sendMessage("");
            }

            // Show help when no args or "help" subcommand
            if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
                sendHelp(sender);
                return true;
            }

            if (args[0].equalsIgnoreCase("info")) {
                // Count prefab ships (non-custom) and custom ships
                int prefabLoaded = 0, prefabUnloaded = 0;
                int customLoaded = 0, customUnloaded = 0;

                for (ShipInstance ship : ShipRegistry.getAllShips()) {
                    boolean loaded = ship.vehicle.getLocation().isChunkLoaded();
                    if ("custom".equals(ship.shipType)) {
                        if (loaded) customLoaded++; else customUnloaded++;
                    } else {
                        if (loaded) prefabLoaded++; else prefabUnloaded++;
                    }
                }

                // Count ship wheels not on assembled ships
                int wheelsLoaded = 0, wheelsUnloaded = 0;
                for (ShipWheelData wheel : shipWheelManager.getWheels()) {
                    if (!wheel.isAssembled()) {
                        boolean loaded = wheel.getBlockLocation().isChunkLoaded();
                        if (loaded) wheelsLoaded++; else wheelsUnloaded++;
                    }
                }

                sender.sendMessage("§6=== BlockShipsRU: статистика ===");
                sender.sendMessage("§eГотовые корабли: §a" + prefabLoaded + " загружено§7, §c" + prefabUnloaded + " выгружено");
                sender.sendMessage("§eШтурвалы: §a" + wheelsLoaded + " загружено§7, §c" + wheelsUnloaded + " выгружено");
                sender.sendMessage("§eСобранные корабли: §a" + customLoaded + " загружено§7, §c" + customUnloaded + " выгружено");
                return true;
            }

            if (args[0].equalsIgnoreCase("reload")) {
                if (!sender.hasPermission("blockships.reload")) {
                    sender.sendMessage("Недостаточно прав для перезагрузки плагина.");
                    return true;
                }
                reloadConfig();
                // Reload global physics config
                ShipInstance.loadGlobalPhysicsConfig(this);
                // Re-initialize ship-to-ship collision coordinator with new config
                boolean reloadedEnabled = getConfig().getBoolean("collision.ship-to-ship-enabled", true);
                int reloadedMaxCollisions = getConfig().getInt("collision.ship-to-ship-max-collisions", 20);
                ShipCollisionCoordinator.init(this, reloadedEnabled, reloadedMaxCollisions);
                if (displayShip != null) {
                    displayShip.reload();
                }
                // Reload block configuration
                BlockConfigManager.getInstance().reloadConfig();
                // Reload special drowned config
                if (specialDrownedListener != null) {
                    specialDrownedListener.reloadConfig();
                }
                sender.sendMessage("Конфигурация BlockShipsRU перезагружена.");
                return true;
            }

            if (args[0].equalsIgnoreCase("give")) {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Эту команду может использовать только игрок.");
                    return true;
                }

                if (!sender.hasPermission("blockships.give")) {
                    sender.sendMessage("Недостаточно прав для выдачи корабельных предметов.");
                    return true;
                }

                if (args.length < 2) {
                    sendGiveUsage(sender);
                    return true;
                }

                String itemType = args[1].toLowerCase(Locale.ROOT);

                // Custom block ships are assembled through a placed wheel, not a prefab kit.
                if (itemType.equals("ship_wheel") || itemType.equals("custom")) {
                    ItemStack wheel = displayShip.createShipWheelItem();
                    player.getInventory().addItem(wheel);
                    if (itemType.equals("custom")) {
                        sender.sendMessage("Штурвал для кастомного корабля выдан.");
                        sender.sendMessage("§7Поставь его на свою постройку и нажми ПКМ, чтобы открыть меню сборки.");
                    } else {
                        sender.sendMessage("Штурвал выдан.");
                    }
                    return true;
                }

                // Verify this is a real prefab ship kit, not a technical config entry like ships.custom.
                if (!isPrefabShipType(itemType)) {
                    sender.sendMessage("Неизвестный предмет: " + itemType);
                    sendGiveUsage(sender);
                    return true;
                }

                // Create ship kit with default wood (SPRUCE) and banner (WHITE)
                ItemStack defaultBanner = new ItemStack(Material.WHITE_BANNER);
                ItemStack shipKit = DisplayShip.createShipKit(itemType, defaultBanner, "SPRUCE", this);

                // Give to player
                player.getInventory().addItem(shipKit);
                sender.sendMessage("Набор выдан: " + getGiveItemDisplayName(itemType) + " §7(" + itemType + ")");
                return true;
            }

            if (args[0].equalsIgnoreCase("spawndrowned")) {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Эту команду может использовать только игрок.");
                    return true;
                }

                if (!sender.hasPermission("blockships.give")) {
                    sender.sendMessage("Недостаточно прав для призыва утопленника.");
                    return true;
                }

                if (specialDrownedListener == null) {
                    sender.sendMessage("Призыв редкого утопленника не инициализирован.");
                    return true;
                }

                var drowned = specialDrownedListener.spawnSpecialDrowned(player.getLocation());
                if (drowned != null) {
                    sender.sendMessage("Редкий утопленник призван.");
                } else {
                    sender.sendMessage("Не удалось призвать редкого утопленника.");
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("dismount")) {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Эту команду может использовать только игрок.");
                    return true;
                }

                if (!sender.hasPermission("blockships.dismount")) {
                    sender.sendMessage("Недостаточно прав для этой команды.");
                    return true;
                }

                if (ShipInstance.dismountPlayer(player)) {
                    sender.sendMessage("Ты слез с корабля.");
                } else {
                    sender.sendMessage("Ты сейчас не на корабле.");
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("highlightseats")) {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Эту команду может использовать только игрок.");
                    return true;
                }

                ShipInstance ship = findLookedAtShip(player);
                if (ship == null) {
                    sender.sendMessage("§cТы не смотришь на корабль.");
                    return true;
                }

                shipWheelManager.highlightSeats(player, ship);
                return true;
            }

            if (args[0].equalsIgnoreCase("highlightcolliders")) {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Эту команду может использовать только игрок.");
                    return true;
                }

                ShipInstance ship = findLookedAtShip(player);
                if (ship == null) {
                    sender.sendMessage("§cТы не смотришь на корабль.");
                    return true;
                }

                boolean anyGlowing = ship.colliders.stream().anyMatch(c -> c.entity.isGlowing());
                boolean newState = !anyGlowing;
                for (var c : ship.colliders) {
                    c.entity.setGlowing(newState);
                }
                sender.sendMessage(newState ? "§aКоллизии подсвечены." : "§7Подсветка коллизий выключена.");
                return true;
            }

            if (args[0].equalsIgnoreCase("recipes")) {
                if (!sender.hasPermission("blockships.recipes")) {
                    sender.sendMessage("Недостаточно прав для открытия рецептов.");
                    return true;
                }

                // Determine target player
                Player targetPlayer;
                if (args.length >= 2) {
                    // Target specified player
                    targetPlayer = Bukkit.getPlayer(args[1]);
                    if (targetPlayer == null) {
                        sender.sendMessage("Игрок не найден: " + args[1]);
                        return true;
                    }
                } else {
                    // Target self (must be a player)
                    if (!(sender instanceof Player)) {
                        sender.sendMessage("Из консоли нужно указать игрока: /blockships recipes <player>");
                        return true;
                    }
                    targetPlayer = (Player) sender;
                }

                // Unlock all plugin recipes
                int unlockedCount = displayShip.unlockAllRecipes(targetPlayer);

                if (targetPlayer.equals(sender)) {
                    sender.sendMessage("Открыто рецептов BlockShipsRU: " + unlockedCount);
                } else {
                    sender.sendMessage("Открыто рецептов BlockShipsRU для " + targetPlayer.getName() + ": " + unlockedCount);
                    targetPlayer.sendMessage("Тебе открыли рецепты BlockShipsRU: " + unlockedCount);
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("forcedisassembleall")) {
                if (!sender.hasPermission("blockships.admin")) {
                    sender.sendMessage("Недостаточно прав для этой команды.");
                    return true;
                }

                if (args.length < 2 || !args[1].equalsIgnoreCase("confirm")) {
                    sender.sendMessage("§c§lВнимание");
                    sender.sendMessage("§cКоманда §lпринудительно разберет все собранные корабли§c.");
                    sender.sendMessage("");
                    sender.sendMessage("§7Для подтверждения введи §e/blockships forcedisassembleall confirm§7.");
                    return true;
                }

                int count = 0;
                int failed = 0;

                // Get all wheels and force-disassemble assembled ones
                // Copy to avoid ConcurrentModificationException (disassembly updates wheel locations)
                for (ShipWheelData wheelData : new java.util.ArrayList<>(shipWheelManager.getWheels())) {
                    if (wheelData.isAssembled()) {
                        // Pass null for player - messages not needed for batch operation
                        boolean success = shipWheelManager.disassembleShip(null, wheelData, true);
                        if (success) count++;
                        else failed++;
                    }
                }

                sender.sendMessage("Принудительно разобрано кораблей: " + count +
                    (failed > 0 ? " (ошибок: " + failed + ")" : ""));
                return true;
            }

            if (args[0].equalsIgnoreCase("killentities")) {
                if (!sender.hasPermission("blockships.admin")) {
                    sender.sendMessage("Недостаточно прав для этой команды.");
                    return true;
                }

                if (args.length < 2 || !args[1].equalsIgnoreCase("confirm")) {
                    sender.sendMessage("§c§lВнимание");
                    sender.sendMessage("§cКоманда §lудалит все сущности BlockShipsRU§c во всех мирах.");
                    sender.sendMessage("");
                    sender.sendMessage("§7Для подтверждения введи §e/blockships killentities confirm§7.");
                    return true;
                }

                int removedCount = 0;

                // Before destroying, collect ship info for YAML cleanup
                List<ShipInstance> shipsToRemove = new ArrayList<>(ShipRegistry.getAllShips());
                int shipCount = shipsToRemove.size();

                // Destroy all registered ships (cleans up entities)
                ShipRegistry.destroyAll();

                // Clean up YAML storage for destroyed ships (only loaded chunks)
                ShipWorldData shipWorldData = displayShip.getShipWorldData();
                for (ShipInstance ship : shipsToRemove) {
                    World world = ship.vehicle.getLocation().getWorld();
                    if (world != null) {
                        shipWorldData.removeShip(world, ship.id);
                    }
                }
                shipWorldData.saveAllChunkIndices();

                // Then clean up any orphaned entities with ship tags
                for (World world : Bukkit.getWorlds()) {
                    for (Entity entity : world.getEntities()) {
                        if (ShipTags.isShipEntity(entity.getScoreboardTags())) {
                            entity.remove();
                            removedCount++;
                        }
                    }
                }

                sender.sendMessage("Уничтожено зарегистрированных кораблей: " + shipCount +
                    ", удалено потерянных сущностей: " + removedCount);
                return true;
            }
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!command.getName().equalsIgnoreCase("blockships")) {
            return null;
        }

        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // Complete subcommands based on permissions
            List<String> subcommands = new ArrayList<>();
            subcommands.add("help");
            subcommands.add("info");
            subcommands.add("dismount");
            subcommands.add("highlightseats");
            subcommands.add("highlightcolliders");
            if (sender.hasPermission("blockships.reload")) subcommands.add("reload");
            if (sender.hasPermission("blockships.give")) {
                subcommands.add("give");
                subcommands.add("spawndrowned");
            }
            if (sender.hasPermission("blockships.recipes")) subcommands.add("recipes");
            if (sender.hasPermission("blockships.admin")) {
                subcommands.add("forcedisassembleall");
                subcommands.add("killentities");
            }

            for (String sub : subcommands) {
                if (sub.toLowerCase().startsWith(args[0].toLowerCase())) {
                    completions.add(sub);
                }
            }
        } else if (args.length == 2) {
            String subcommand = args[0].toLowerCase();

            if (subcommand.equals("give") && sender.hasPermission("blockships.give")) {
                for (String type : getGiveItemTypes()) {
                    if (type.toLowerCase().startsWith(args[1].toLowerCase())) {
                        completions.add(type);
                    }
                }
            } else if (subcommand.equals("recipes") && sender.hasPermission("blockships.recipes")) {
                // Complete online player names
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
                        completions.add(player.getName());
                    }
                }
            } else if ((subcommand.equals("forcedisassembleall") || subcommand.equals("killentities"))
                    && sender.hasPermission("blockships.admin")) {
                // Complete with "confirm" for dangerous commands
                if ("confirm".startsWith(args[1].toLowerCase())) {
                    completions.add("confirm");
                }
            }
        }

        return completions;
    }
}
