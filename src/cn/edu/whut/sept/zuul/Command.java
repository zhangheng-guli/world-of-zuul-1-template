package cn.edu.whut.sept.zuul;
/**
 * 一条解析好的命令，里面存命令词和第二个词。
 * 命令词为 null 说明用户输入的东西没被认出来。
 *
 * @author 张衡
 * @version 1.0
 */
public class Command
{
    /** 命令词，比如 go、help、quit，认不出来时为 null */
    private String commandWord;
    /** 第二个词，比如 go 后面的方向，没写时为 null */
    private String secondWord;

    /**
     * 构造一条命令。
     *
     * @param firstWord 命令词，无法识别时传 null
     * @param secondWord 第二个词，没写时传 null
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 取命令词。
     *
     * @return 命令词，无法识别时是 null
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 取第二个词。
     *
     * @return 第二个词，没写时是 null
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断这条命令有没有被认出来。
     *
     * @return 认不出来返回 true
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断命令后面有没有跟第二个词。
     *
     * @return 有第二个词返回 true
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}