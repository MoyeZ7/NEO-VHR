package com.neovhr.dto;

import java.util.ArrayList;
import java.util.List;

public record MenuNode(
    Long menuId,
    Long parentId,
    String menuName,
    String menuType,
    String path,
    String component,
    String icon,
    String perms,
    Integer sort,
    List<MenuNode> children
) {
  public MenuNode withChildren(List<MenuNode> nextChildren) {
    return new MenuNode(menuId, parentId, menuName, menuType, path, component, icon, perms, sort, nextChildren);
  }

  public static MenuNode emptyChildren(Long menuId, Long parentId, String menuName, String menuType, String path,
      String component, String icon, String perms, Integer sort) {
    return new MenuNode(menuId, parentId, menuName, menuType, path, component, icon, perms, sort, new ArrayList<>());
  }
}
