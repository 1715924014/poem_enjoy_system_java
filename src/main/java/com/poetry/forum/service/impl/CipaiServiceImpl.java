package com.poetry.forum.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.dto.response.CipaiVO;
import com.poetry.forum.entity.Cipai;
import com.poetry.forum.exception.BusinessException;
import com.poetry.forum.mapper.CipaiMapper;
import com.poetry.forum.service.CipaiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 词牌服务实现类
 */
@Service
@Slf4j
public class CipaiServiceImpl implements CipaiService {

    @Autowired
    private CipaiMapper cipaiMapper;

    @Override
    public List<CipaiVO> getCipaiList() {
        List<Cipai> cipaiList = cipaiMapper.selectList(
            new QueryWrapper<Cipai>().orderByAsc("name")
        );

        return cipaiList.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    @Override
    public CipaiVO getCipaiById(Integer id) {
        Cipai cipai = cipaiMapper.selectById(id);
        if (cipai == null) {
            throw new BusinessException("词牌不存在");
        }
        return convertToVO(cipai);
    }

    @Override
    public CipaiVO getCipaiByName(String name) {
        Cipai cipai = cipaiMapper.selectOne(
            new QueryWrapper<Cipai>().eq("name", name)
        );
        if (cipai == null) {
            throw new BusinessException("词牌不存在");
        }
        return convertToVO(cipai);
    }

    @Override
    public List<CipaiVO> searchCipai(String keyword) {
        if (StrUtil.isBlank(keyword)) {
            return getCipaiList();
        }

        // 搜索词牌名或别名
        List<Cipai> cipaiList = cipaiMapper.selectList(
            new QueryWrapper<Cipai>()
                .like("name", keyword)
                .or()
                .like("alias", keyword)
        );

        return cipaiList.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    private CipaiVO convertToVO(Cipai cipai) {
        CipaiVO vo = new CipaiVO();
        BeanUtils.copyProperties(cipai, vo);
        return vo;
    }
}
