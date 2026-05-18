package cn.kmbeast.enums;

/**
 * 文件类型枚举
 */
public enum FileTypeEnum {
    IMAGE(1, "image", "图片"),
    VIDEO(2, "video", "视频"),
    DOCUMENT(3, "document", "文档");

    private final Integer code;
    private final String type;
    private final String desc;

    FileTypeEnum(Integer code, String type, String desc) {
        this.code = code;
        this.type = type;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 根据文件扩展名获取文件类型
     */
    public static FileTypeEnum getByExtension(String extension) {
        if (extension == null) {
            return null;
        }
        extension = extension.toLowerCase();
        if (extension.matches("(jpg|jpeg|png|gif|bmp|webp)")) {
            return IMAGE;
        } else if (extension.matches("(mp4|avi|mov|wmv|flv|mkv)")) {
            return VIDEO;
        } else if (extension.matches("(doc|docx|xls|xlsx|pdf|txt)")) {
            return DOCUMENT;
        }
        return null;
    }
} 