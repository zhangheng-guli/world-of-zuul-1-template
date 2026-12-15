package cn.edu.whut.sept.zuul;
/**
 * 存着游戏里所有合法命令词，顺便负责判断输入是不是命令。
 *
 * @author 张衡
 * @version 1.0
 */
public class CommandWords
{
    /** 合法命令词表，以后加新命令得在这里补一条 */
    private static final String[] validCommands = {
            "go", "quit", "help", "back", "look", "take", "drop", "items"
    };

    /**
     * 构造命令词表，目前没什么要初始化的。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断一个词是不是合法命令。
     *
     * @param aString 要判断的词
     * @return 是合法命令返回 true
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 把所有命令打印在一行里，help 会调这个方法。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
