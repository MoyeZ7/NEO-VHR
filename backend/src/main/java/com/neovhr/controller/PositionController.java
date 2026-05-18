package com.neovhr.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neovhr.common.ApiResponse;
import com.neovhr.domain.SysPosition;
import com.neovhr.mapper.SysPositionMapper;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system/positions")
public class PositionController {
  private final SysPositionMapper positionMapper;

  public PositionController(SysPositionMapper positionMapper) {
    this.positionMapper = positionMapper;
  }

  @GetMapping
  @PreAuthorize("@ss.hasPermi('sys:position:list')")
  public ApiResponse<List<SysPosition>> list() {
    return ApiResponse.ok(positionMapper.selectList(new LambdaQueryWrapper<SysPosition>().orderByAsc(SysPosition::getSort)));
  }

  @PostMapping
  @PreAuthorize("@ss.hasPermi('sys:position:add')")
  public ApiResponse<SysPosition> create(@RequestBody SysPosition position) {
    position.setPositionId(null);
    positionMapper.insert(position);
    return ApiResponse.ok(position);
  }

  @PutMapping("/{positionId}")
  @PreAuthorize("@ss.hasPermi('sys:position:edit')")
  public ApiResponse<SysPosition> update(@PathVariable Long positionId, @RequestBody SysPosition position) {
    position.setPositionId(positionId);
    positionMapper.updateById(position);
    return ApiResponse.ok(position);
  }

  @DeleteMapping("/{positionId}")
  @PreAuthorize("@ss.hasPermi('sys:position:remove')")
  public ApiResponse<Void> delete(@PathVariable Long positionId) {
    positionMapper.deleteById(positionId);
    return ApiResponse.ok();
  }
}
