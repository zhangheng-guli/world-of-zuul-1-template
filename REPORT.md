# 软件工程实训任务报告

姓名：张衡　学号：1024004966　班级：软件 2402

仓库：https://github.com/zhangheng-guli/world-of-zuul-1-template

## 一、样例工程结构分析

样例工程是一个纯文本的探险游戏，玩家输入命令在五个房间之间移动。工程共六个类，放在 `cn.edu.whut.sept.zuul` 包下。

`Main` 很简洁，创建 `Game` 对象后调用 `play()` 启动。`Game` 是核心，`createRooms()` 里建出 outside、theater、pub、lab、office 五个房间并用 `setExit` 把它们按方向连起来，`play()` 是主循环，反复调用 `Parser` 取命令再交给 `processCommand()` 分派。`Parser` 负责读一行输入，用空格切成两个词，包成 `Command` 返回。`Command` 只装数据，保存命令词和第二个词，命令词为 null 表示输入无法识别。`CommandWords` 维护合法命令词表，供 `Parser` 判断输入。`Room` 保存房间描述和一张出口表，键是方向名，值是对面房间。

样例工程类图如下：

```mermaid
classDiagram
    class Main {
        +main(args) void$
    }

    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        -createRooms() void
        +play() void
        -printWelcome() void
        -processCommand(command) boolean
        -printHelp() void
        -goRoom(command) void
        -quit(command) boolean
    }

    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands() void
    }

    class Command {
        -String commandWord
        -String secondWord
        +Command(firstWord, secondWord)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class CommandWords {
        -String[] validCommands$
        +CommandWords()
        +isCommand(aString) boolean
        +showAll() void
    }

    class Room {
        -String description
        -HashMap~String,Room~ exits
        +Room(description)
        +setExit(direction, neighbor) void
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(direction) Room
    }

    Main --> Game
    Game "1" --> "1" Parser
    Game "1" --> "1" Room : currentRoom
    Parser --> CommandWords
    Parser ..> Command : 生成
    Room "*" --> "*" Room : exits
```

从设计上看有两处问题。一是 `Game` 承担的职责过多，既建地图、又跑循环、还负责命令分派，任何一个改动都要改它。二是 `processCommand()` 用一串 `if-else` 分派命令，每加一条命令就要往这个方法里插一个分支，方法会不断膨胀，而且所有改动都挤在同一处，违反开闭原则。

## 二、代码标注

按 Javadoc 规范对包、类、字段、方法、参数逐一补充了注释，新增 `package-info.java` 描述整个包的用途。类注释写清职责，方法注释说明行为和参数含义，`getExit()` 这类会返回 null 的方法在 `@return` 里明确写出了边界情况。

样例工程中 `Game` 的类注释被放在 `package` 语句之上，不符合规范，Javadoc 注释应当紧贴类声明。将其移到了 `public class Game` 正上方。

保持字段注释单独成行，避免和代码写在同一行影响阅读，方法内部只在必要处保留 `//` 说明意图。

## 三、设计改进：命令分派重构

针对 `processCommand()` 的分支膨胀，改成“命令词到处理方法”的映射。

新增 `CommandHandler` 接口，只声明一个 `execute(Command)` 方法，返回 boolean 表示游戏是否结束，标注为 `@FunctionalInterface`，可以直接用方法引用实现。`Game` 里增加 `Map<String, CommandHandler> handlers` 字段，在 `initHandlers()` 中把每条命令和对应方法登记进去，`go`、`back`、`look`、`take`、`drop`、`items`、`quit` 用方法引用，`help` 因为要包一层返回 false，用了 lambda。

重构后 `processCommand()` 只用三步：判断命令是否可识别、从表里取处理器、调用它。新增命令时只需写一个处理方法再加一行 `handlers.put`，这个方法本身不再改动。

借助工具审查发现重构后仍有一处不足：命令词同时存在于 `CommandWords` 的数组和 `handlers` 的键里，需要手工保持一致。如果只在一处添加，就会出现命令被 `Parser` 认出来、但表里查不到处理器的情况，但未做进一步改动。

## 四、功能扩充

### 4.1 back 命令

在 `Game` 中增加 `Deque<Room> history`，玩家每次成功进入新房间前把当前房间压栈，`back` 命令弹出栈顶并设为当前房间。栈为空时提示已经在起点，命令后带多余参数时提示 `Back what?`。

### 4.2 房间物品与 look 命令

新增 `Item` 类，保存名字和重量，重写 `toString()` 以便直接打印成 `laptop (3)` 的形式。`Room` 增加 `List<Item>` 字段和 `addItem`、`removeItem`、`findItem`、`getTotalWeight` 四个方法。`look` 命令输出当前房间的描述和完整物品清单，房间为空时给出提示。

物品名统一使用单个单词，例如 `laptop`、`mug`。是因为 `Parser` 只截取输入的前两个词，`take a laptop` 传进来的第二个词只有 `a`，多词物品名暂时无法识别。

### 4.3 Player 类与 take、drop、items 命令

新增 `Player` 类，保存姓名、当前所在房间、随身物品列表和负重上限（默认为10）。`canCarry()` 判断“现有重量加上待拾取物品是否超过上限”，`getTotalWeight()` 累加随身物品重量，`findItem()` 按名字查找随身物品。

原来挂在 `Game` 上的 `currentRoom` 字段被移除，改为由 `Player` 持有，`Game` 中所有相关位置换成 `player.getCurrentRoom()`。这样位置和背包这类状态归玩家对象管理，`Game` 只负责流程调度。

据此实现三条命令：

- `take`：从当前房间按名字找物品，找不到提示房间里没有，超重提示最多能背多少，成功则从房间移除并加入背包
- `drop`：按名字丢掉一件，`drop all` 一次全部丢回当前房间
- `items`：分两段输出，先是房间里的物品和总重，再是身上的物品和“当前重量 / 上限”

完成全部扩充后的类图如下：

```mermaid
classDiagram
    class Main {
        +main(args) void$
    }

    class Game {
        -Parser parser
        -Player player
        -Map~String,CommandHandler~ handlers
        -Deque~Room~ history
        +Game()
        -initHandlers() void
        -createRooms() void
        +play() void
        -printWelcome() void
        -processCommand(command) boolean
        -printHelp() void
        -goRoom(command) boolean
        -goBack(command) boolean
        -look(command) boolean
        -take(command) boolean
        -drop(command) boolean
        -items(command) boolean
        -quit(command) boolean
    }

    class CommandHandler {
        <<interface>>
        +execute(command) boolean
    }

    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands() void
    }

    class Command {
        -String commandWord
        -String secondWord
        +Command(firstWord, secondWord)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class CommandWords {
        -String[] validCommands$
        +CommandWords()
        +isCommand(aString) boolean
        +showAll() void
    }

    class Room {
        -String description
        -HashMap~String,Room~ exits
        -List~Item~ items
        +Room(description)
        +setExit(direction, neighbor) void
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(direction) Room
        +addItem(item) void
        +removeItem(item) void
        +findItem(name) Item
        +getItems() List~Item~
        +getTotalWeight() int
    }

    class Item {
        -String description
        -int weight
        +Item(description, weight)
        +getDescription() String
        +getWeight() int
        +toString() String
    }

    class Player {
        -String name
        -Room currentRoom
        -List~Item~ items
        -int maxWeight
        +Player(name, startRoom)
        +getName() String
        +getCurrentRoom() Room
        +setCurrentRoom(room) void
        +getItems() List~Item~
        +getMaxWeight() int
        +getTotalWeight() int
        +canCarry(item) boolean
        +findItem(name) Item
    }

    Main --> Game
    Game "1" --> "1" Parser
    Game "1" --> "1" Player
    Game "1" --> "*" CommandHandler : handlers
    Game "1" --> "*" Room : history
    Parser --> CommandWords
    Parser ..> Command : 生成
    Game ..> Command : 参数
    Player "1" --> "1" Room : currentRoom
    Player "1" --> "*" Item : items
    Room "1" --> "*" Item : items
    Room "*" --> "*" Room : exits
```

游戏目前支持的命令：`go`、`back`、`look`、`take`、`drop`、`items`、`help`、`quit`。

## 五、单元测试

测试使用 JUnit 5，放在与 `src` 同级的 `test` 目录下，共四个测试类、15 个用例。

`CommandWordsTest` 覆盖命令词判断：八条合法命令返回 true，非法词、空串、null 返回 false。

`RoomTest` 覆盖房间行为：出口设置后能按方向取回同一对象，没有出口的方向返回 null，物品的增删、按名查找、总重累加各一个用例。

`PlayerTest` 覆盖玩家状态：初始房间正确，切换房间生效，空背包重量为 0，负重累加正确，边界情况专门测了一组——背包已有 8 时，再拿重量 2 的物品恰好达到上限 10 允许，重量 3 的物品则拒绝。

`CommandTest` 覆盖命令对象：命令词非空时不是未知命令，命令词为 null 时 `isUnknown()` 返回 true，没有第二个词时 `hasSecondWord()` 返回 false 且取值为 null。

## 六、体会与小结

先把样例代码读了一遍，再动手改，很有收获。 最开始感觉 `Game` 里那串 `if-else` 也没什么问题，其实也能跑，但是想了想加 `back` 命令的话，改完命令词表，还得回头往 `processCommand()` 里插分支，两处都要动。换成命令表以后，后面几条命令基本就是复制粘贴改个名字，不用动`processCommand()`。

另外注释写起来比想象中花时间，之前习惯写代码+少量注释，这次要给每个方法写清楚参数和返回值，还是有点挑战的。

总的来说，工程从小变大之前先把结构理顺，成本最低，等到功能堆起来再重构，改动面会大得多。
