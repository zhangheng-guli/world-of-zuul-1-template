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
 * @version 1.0
 */
public class Game
{
    /** 命令解析器，把用户敲的一行变成命令 */
    private Parser parser;
    /** 玩家现在在哪个房间 */
    private Room currentRoom;
    /** 命令词和处理方法的对照表 */
    private Map<String, CommandHandler> handlers;
    /** 走过的房间，back 用 */
    private Deque<Room> history = new ArrayDeque<>();


    /**
     * 创建游戏并初始化内部数据和解析器。
     */
    public Game()
    {
        createRooms();
        parser = new Parser();
        initHandlers();
    }

    /**
     * 把每条命令和它对应的处理方法登记到命令表里。
     */
    private void initHandlers()
    {
        handlers = new HashMap<>();
        handlers.put("help", command -> {
            printHelp();
            return false;
        });
        handlers.put("go", this::goRoom);
        handlers.put("back", this::goBack);
        handlers.put("look", this::look);
        handlers.put("quit", this::quit);
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫。
     */
    private void createRooms()
    {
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

        lab.addItem(new Item("a laptop", 3));
        lab.addItem(new Item("a keyboard", 1));
        office.addItem(new Item("a coffee mug", 1));
        pub.addItem(new Item("a bottle of beer", 2));
        theater.addItem(new Item("a chair", 5));

        currentRoom = outside;
    }

    /**
     * 游戏主控循环，直到用户输入退出命令后结束整个程序。
     */
    public void play()
    {
        printWelcome();
        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息。
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令，按命令词从命令表里找出对应的处理方法。
     *
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false
     */
    private boolean processCommand(Command command)
    {
        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        CommandHandler handler = handlers.get(command.getCommandWord());
        if(handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return handler.execute(command);
    }

    /**
     * 执行help指令，在终端打印游戏帮助信息。
     */
    private void printHelp()
    {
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
    private boolean goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Go where?");
            return false;
        }

        String direction = command.getSecondWord();
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            history.push(currentRoom);
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
        }
        return false;
    }

    /**
     * 退回到上一个房间。
     *
     * @param command 用户输入的命令
     * @return 游戏是否结束，这里固定 false
     */
    private boolean goBack(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Back what?");
            return false;
        }
        if(history.isEmpty()) {
            System.out.println("You are already at the start.");
            return false;
        }
        currentRoom = history.pop();
        System.out.println(currentRoom.getLongDescription());
        return false;
    }

    /**
     * 查看当前房间和房间里的物品。
     *
     * @param command 用户输入的命令
     * @return 游戏是否结束，这里固定false
     */
    private boolean look(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Look what?");
            return false;
        }
        System.out.println(currentRoom.getLongDescription());
        if(currentRoom.getItems().isEmpty()) {
            System.out.println("There is nothing here.");
            return false;
        }
        System.out.println("You can see:");
        for(Item item : currentRoom.getItems()) {
            System.out.println("  " + item);
        }
        return false;
    }

    /**
     * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出。
     *
     * @param command 用户输入的命令
     * @return 如果游戏需要退出则返回true，否则返回false
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;
        }
    }
}