package cn.edu.whut.sept.zuul;

/**
 * 命令处理接口。每条游戏命令写一个实现，负责这条命令真正要做的事。
 *
 * @author 张衡
 * @version 1.0
 */
@FunctionalInterface
public interface CommandHandler
{
    /**
     * 执行一条命令。
     *
     * @param command 要执行的命令
     * @return 需要结束游戏返回 true，否则返回 false
     */
    boolean execute(Command command);
}
