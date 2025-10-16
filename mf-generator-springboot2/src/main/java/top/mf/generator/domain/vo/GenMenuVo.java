package top.mf.generator.domain.vo;

import lombok.Data;

@Data
public class GenMenuVo {
    private Long menuId;
    private Long parentId;
    private String menuName;
}