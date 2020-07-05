package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.entity.TfStandingBook;
import org.jeecg.modules.finance.mapper.TfStandingBookMapper;
import org.jeecg.modules.finance.service.ITfStandingBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 合同台账
 * @Author: jeecg-boot
 * @Date:   2020-06-15
 * @Version: V1.0
 */
@Service
public class TfStandingBookServiceImpl extends ServiceImpl<TfStandingBookMapper, TfStandingBook> implements ITfStandingBookService {

    @Autowired
    private TfStandingBookMapper bookmapper;

    @Override
    public List<TfCostobject> queryChildData(String id) {
        return bookmapper.queryChildData(id);
    }
}
