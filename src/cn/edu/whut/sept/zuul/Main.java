package cn.edu.whut.sept.zuul;
/**
 * 程序入口，创建 Game 对象然后开始游戏。
 *
 * @author 张衡
 * @version 1.0
 */
public class Main {
    /**
     * 启动游戏。
     *
     * @param args 命令行参数，这里没用到
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}

