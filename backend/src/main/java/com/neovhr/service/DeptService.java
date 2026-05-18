package com.neovhr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neovhr.domain.SysDept;
import com.neovhr.dto.DeptNode;
import com.neovhr.mapper.SysDeptMapper;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeptService {
  private final SysDeptMapper deptMapper;

  public DeptService(SysDeptMapper deptMapper) {
    this.deptMapper = deptMapper;
  }

  public List<DeptNode> tree() {
    List<DeptNode> nodes = deptMapper.selectList(new LambdaQueryWrapper<SysDept>().orderByAsc(SysDept::getSort)).stream()
        .map(this::toNode)
        .sorted(Comparator.comparing(DeptNode::sort, Comparator.nullsLast(Integer::compareTo)))
        .toList();
    Map<Long, List<DeptNode>> byParent = nodes.stream().collect(Collectors.groupingBy(DeptNode::parentId));
    return attach(byParent.getOrDefault(0L, List.of()), byParent);
  }

  public SysDept save(SysDept dept) {
    if (dept.getDeptId() == null) {
      dept.setAncestors(resolveAncestors(dept.getParentId()));
      deptMapper.insert(dept);
    } else {
      deptMapper.updateById(dept);
    }
    return dept;
  }

  @Transactional
  public void cascadeDelete(Long deptId) {
    SysDept dept = deptMapper.selectById(deptId);
    if (dept == null) {
      return;
    }
    List<SysDept> children = deptMapper.selectList(new LambdaQueryWrapper<SysDept>().eq(SysDept::getParentId, deptId));
    for (SysDept child : children) {
      cascadeDelete(child.getDeptId());
    }
    deptMapper.deleteById(deptId);
  }

  private String resolveAncestors(Long parentId) {
    if (parentId == null || parentId == 0) {
      return "0";
    }
    SysDept parent = deptMapper.selectById(parentId);
    return parent == null ? "0" : parent.getAncestors() + "," + parentId + ",";
  }

  private List<DeptNode> attach(List<DeptNode> parents, Map<Long, List<DeptNode>> byParent) {
    return parents.stream().map(node -> node.withChildren(attach(byParent.getOrDefault(node.deptId(), List.of()), byParent))).toList();
  }

  private DeptNode toNode(SysDept dept) {
    return DeptNode.leaf(dept.getDeptId(), dept.getParentId(), dept.getAncestors(), dept.getDeptName(), dept.getSort(),
        dept.getLeader(), dept.getStatus());
  }
}
