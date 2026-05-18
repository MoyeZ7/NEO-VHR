package com.neovhr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neovhr.domain.SalarySuit;
import com.neovhr.mapper.SalarySuitMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SalarySuitService {
  private final SalarySuitMapper suitMapper;

  public SalarySuitService(SalarySuitMapper suitMapper) {
    this.suitMapper = suitMapper;
  }

  public List<SalarySuit> list() {
    return suitMapper.selectList(new LambdaQueryWrapper<SalarySuit>().orderByAsc(SalarySuit::getSuitId));
  }

  public SalarySuit save(SalarySuit suit) {
    if (suit.getSuitId() == null) {
      suitMapper.insert(suit);
    } else {
      suitMapper.updateById(suit);
    }
    return suit;
  }

  public void delete(Long suitId) {
    suitMapper.deleteById(suitId);
  }
}
