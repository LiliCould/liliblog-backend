package cn.lilicould.liliblog.enums;

import lombok.Getter;

/**
 * 留言场景枚举
 *
 * <p>留言表通过 scene 区分留言所属页面，后续新增留言墙只需在这里加一项。</p>
 */
@Getter
public enum MessageScene {
    ABOUT("about", "关于页"),
    ;

    private final String code;
    private final String name;

    MessageScene(String code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 判断场景标识是否合法
     */
    public static boolean isValid(String code) {
        if (code == null) {
            return false;
        }
        for (MessageScene scene : values()) {
            if (scene.code.equals(code)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 根据场景标识获取枚举，非法值返回 null
     */
    public static MessageScene of(String code) {
        for (MessageScene scene : values()) {
            if (scene.code.equals(code)) {
                return scene;
            }
        }
        return null;
    }
}
