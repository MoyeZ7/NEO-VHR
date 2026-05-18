package com.neovhr.service;

import com.neovhr.domain.SysMenu;
import com.neovhr.dto.MenuNode;
import com.neovhr.mapper.SysMenuMapper;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class MenuService {
  private final SysMenuMapper menuMapper;

  public MenuService(SysMenuMapper menuMapper) {
    this.menuMapper = menuMapper;
  }

  public List<MenuNode> userMenuTree(Long userId) {
    List<MenuNode> nodes = menuMapper.selectMenusByUserId(userId).stream()
        .filter(menu -> menu.getVisible() == null || menu.getVisible() == 1)
        .map(this::toNode)
        .sorted(Comparator.comparing(MenuNode::sort, Comparator.nullsLast(Integer::compareTo)))
        .toList();
    Map<Long, List<MenuNode>> byParent = nodes.stream().collect(Collectors.groupingBy(MenuNode::parentId));
    return attachChildren(byParent.getOrDefault(0L, List.of()), byParent);
  }

  private List<MenuNode> attachChildren(List<MenuNode> parents, Map<Long, List<MenuNode>> byParent) {
    return parents.stream()
        .map(node -> node.withChildren(attachChildren(byParent.getOrDefault(node.menuId(), List.of()), byParent)))
        .toList();
  }

  private MenuNode toNode(SysMenu menu) {
    return MenuNode.emptyChildren(menu.getMenuId(), menu.getParentId(), menu.getMenuName(), menu.getMenuType(),
        menu.getPath(), menu.getComponent(), menu.getIcon(), menu.getPerms(), menu.getSort());
  }
}
