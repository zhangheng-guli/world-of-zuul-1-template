package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * 游戏主类。负责建好地图、读用户输入、执行命令，一直循环到玩家退出。
 *
 * @author Michael Kölling and David J. Barnes
 * @author 张衡（补充标注）
 * @version 1.1
 */
public class Game {
    /**
     * 命令解析器，把用户敲的一行变成命令
     */
    private Parser parser;
    /**
     * 玩家
     */
    private Player player;
    /**
     * 命令词和处理方法的对照表
     */
    private Map<String, CommandHandler> handlers;
    /**
     * 走过的房间，back 用
     */
    private Deque<Room> history = new ArrayDeque<>();


    /**
     * 创建游戏并初始化内部数据和解析器。
     */
    public Game() {
        createRooms();
        parser = new Parser();
        initHandlers();
    }

    /**
     * 把每条命令和它对应的处理方法登记到命令表里。
     */
    private void initHandlers() {
        handlers = new HashMap<>();
        handlers.put("help", command -> {
            printHelp();
            return false;
        });
        handlers.put("go", this::goRoom);
        handlers.put("back", this::goBack);
        handlers.put("look", this::look);
        handlers.put("take", this::take);
        handlers.put("drop", this::drop);
        handlers.put("items", this::items);
        handlers.put("quit", this::quit);
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫。
     */
    private void createRooms() {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        theater.setExit("west", outside);
        pub.setExit("east", outside);
        lab.setExit("north", outside);
        lab.setExit("east", office);
        office.setExit("west", lab);

        lab.addItem(new Item("laptop", 3));
        lab.addItem(new Item("keyboard", 1));
        office.addItem(new Item("mug", 1));
        pub.addItem(new Item("beer", 2));
        theater.addItem(new Item("chair", 5));

        player = new Player("张三", outside);

    }

    /**
     * 游戏主控循环，直到用户输入退出命令后结束整个程序。
     */
    public void play() {
        printWelcome();
        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息。
     */
    private void printWelcome() {
        System.out.println();
        System.out.println("Welcome to the World of Zuul, " + player.getName() + "!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令，按命令词从命令表里找出对应的处理方法。
     *
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false
     */
    private boolean processCommand(Command command) {
        if (command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        CommandHandler handler = handlers.get(command.getCommandWord());
        if (handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return handler.execute(command);
    }

    /**
     * 执行help指令，在终端打印游戏帮助信息。
     */
    private void printHelp() {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行 go 命令，往指定方向走一步，那边没门就提示一句。
     *
     * @param command 用户输入的命令，第二个词是方向
     * @return 总是返回 false，表示游戏继续
     */
    private boolean goRoom(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Go where?");
            return false;
        }

        String direction = command.getSecondWord();
        Room nextRoom = player.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        } else {
            history.push(player.getCurrentRoom());
            player.setCurrentRoom(nextRoom);
            System.out.println(nextRoom.getLongDescription());
        }
        return false;
    }

    /**
     * 退回到上一个房间。
     *
     * @param command 用户输入的命令
     * @return 游戏是否结束，这里固定 false
     */
    private boolean goBack(Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Back what?");
            return false;
        }
        if (history.isEmpty()) {
            System.out.println("You are already at the start.");
            return false;
        }
        player.setCurrentRoom(history.pop());
        System.out.println(player.getCurrentRoom().getLongDescription());
        return false;
    }

    /**
     * 查看当前房间和房间里的物品。
     *
     * @param command 用户输入的命令
     * @return 游戏是否结束，这里固定false
     */
    private boolean look(Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Look what?");
            return false;
        }
        Room room = player.getCurrentRoom();
        System.out.println(room.getLongDescription());
        if (room.getItems().isEmpty()) {
            System.out.println("There is nothing here.");
            return false;
        }
        System.out.println("You can see:");
        for (Item item : room.getItems()) {
            System.out.println("  " + item);
        }
        return false;
    }

    /**
     * 捡起房间里的物品。
     *
     * @param command 用户输入的命令，第二个词是物品名
     * @return 总是 false
     */
    private boolean take(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Take what?");
            return false;
        }
        String name = command.getSecondWord();
        Item item = player.getCurrentRoom().findItem(name);
        if (item == null) {
            System.out.println("There is no " + name + " here.");
            return false;
        }
        if (!player.canCarry(item)) {
            System.out.println("That would be too heavy. You can carry at most "
                    + player.getMaxWeight() + ".");
            return false;
        }
        player.getCurrentRoom().removeItem(item);
        player.getItems().add(item);
        System.out.println("You take the " + name + ".");
        return false;
    }

    /**
     * 丢掉身上的物品，drop all 一次全丢。
     *
     * @param command 用户输入的命令，第二个词是物品名或 all
     * @return 总是 false
     */
    private boolean drop(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return false;
        }
        String name = command.getSecondWord();
        if (name.equals("all")) {
            if (player.getItems().isEmpty()) {
                System.out.println("You are carrying nothing.");
                return false;
            }
            for (Item item : player.getItems()) {
                player.getCurrentRoom().addItem(item);
            }
            System.out.println("You drop everything.");
            player.getItems().clear();
            return false;
        }
        Item item = player.findItem(name);
        if (item == null) {
            System.out.println("You don't have a " + name + ".");
            return false;
        }
        player.getItems().remove(item);
        player.getCurrentRoom().addItem(item);
        System.out.println("You drop the " + name + ".");
        return false;
    }

    /**
     * 列出房间物品和随身物品，各自带总重量。
     *
     * @param command 用户输入的命令
     * @return 总是 false
     */
    private boolean items(Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Items what?");
            return false;
        }
        Room room = player.getCurrentRoom();
        System.out.println("In this room:");
        if (room.getItems().isEmpty()) {
            System.out.println("  nothing");
        } else {
            for (Item item : room.getItems()) {
                System.out.println("  " + item);
            }
        }
        System.out.println("  total weight: " + room.getTotalWeight());

        System.out.println("You are carrying:");
        if (player.getItems().isEmpty()) {
            System.out.println("  nothing");
        } else {
            for (Item item : player.getItems()) {
                System.out.println("  " + item);
            }
        }
        System.out.println("  total weight: " + player.getTotalWeight()
                + " / " + player.getMaxWeight());
        return false;
    }

    /**
     * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出。
     *
     * @param command 用户输入的命令
     * @return 如果游戏需要退出则返回true，否则返回false
     */
    private boolean quit(Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        } else {
            return true;
        }
    }
}