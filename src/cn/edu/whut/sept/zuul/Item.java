package cn.edu.whut.sept.zuul;

/**
 * 房间里的物品，带描述和重量。
 *
 * @author 张衡
 * @version 1.0
 */
public class Item
{
    /** 物品名，后面 take 命令靠它认东西 */
    private String description;
    /** 重量 */
    private int weight;

    /**
     * @param description 物品名
     * @param weight 重量
     */
    public Item(String description, int weight)
    {
        this.description = description;
        this.weight = weight;
    }

    /**
     * @return 物品名
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * @return 重量
     */
    public int getWeight()
    {
        return weight;
    }

    @Override
    public String toString()
    {
        return description + " (" + weight + ")";
    }
}