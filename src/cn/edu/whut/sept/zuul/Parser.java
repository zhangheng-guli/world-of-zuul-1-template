package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 从控制台读一行，切成命令词和第二个词，再包成 Command 返回。
 * 命令词不在命令表里时，返回的 Command 里命令词是 null。
 *
 * @author 张衡
 * @version 1.0
 */
public class Parser
{
    /** 合法命令词表，用来判断第一个词 */
    private CommandWords commands;
    /** 读标准输入的扫描器 */
    private Scanner reader;

    /**
     * 构造解析器，把命令词表和输入流准备好。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 读一行输入并解析成命令。会先打印提示符，然后等用户敲回车。
     *
     * @return 解析出来的命令，命令词认不出来时命令词为 null
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");
        inputLine = reader.nextLine();
        Scanner tokenizer = new Scanner(inputLine);

        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 打印所有合法命令。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
