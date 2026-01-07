package com.poetry.forum.service;

import com.poetry.forum.dto.response.CipaiVO;

import java.util.List;

/**
 * 词牌服务接口
 */
public interface CipaiService {

    /**
     * 获取所有词牌
     */
    List<CipaiVO> getCipaiList();

    /**
     * 根据ID获取词牌详情
     */
    CipaiVO getCipaiById(Integer id);

    /**
     * 根据词牌名获取详情
     */
    CipaiVO getCipaiByName(String name);

    /**
     * 搜索词牌
     */
    List<CipaiVO> searchCipai(String keyword);
}
