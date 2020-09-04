package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfContractManagement;
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.mapper.TfContractManagementMapper;
import org.jeecg.modules.finance.mapper.TfCostobjectMapper;
import org.jeecg.modules.finance.service.ITfContractManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 合同管理
 * @Author: jeecg-boot
 * @Date:   2020-06-10
 * @Version: V1.0
 */
@Service
public class TfContractManagementServiceImpl extends ServiceImpl<TfContractManagementMapper, TfContractManagement> implements ITfContractManagementService {
    @Autowired
    private TfContractManagementMapper tfContractManagementMapper;
    @Autowired
    private TfCostobjectMapper tfCostobjectMapper;

    @Override
    @Transactional
    public void saveMain(TfContractManagement tfContractManagement, List<TfCostobject> tfCostobjectList) {
        tfContractManagementMapper.insert(tfContractManagement);
        if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
            for(TfCostobject entity:tfCostobjectList) {
                //外键设置
                entity.setTfcoInfotypeid(tfContractManagement.getId());
                tfCostobjectMapper.insert(entity);
            }
        }
    }

    @Override
    @Transactional
    public void updateMain(TfContractManagement tfContractManagement,List<TfCostobject> tfCostobjectList) {
        tfContractManagementMapper.updateById(tfContractManagement);

        //1.先删除子表数据
        tfCostobjectMapper.deleteByMainId(tfContractManagement.getId());

        //2.子表数据重新插入
        if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
            for(TfCostobject entity:tfCostobjectList) {
                //外键设置
                entity.setTfcoInfotypeid(tfContractManagement.getId());
                tfCostobjectMapper.insert(entity);
            }
        }
    }

    @Override
    @Transactional
    public void delMain(String id) {
        tfCostobjectMapper.deleteByMainId(id);
        tfContractManagementMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void delBatchMain(Collection<? extends Serializable> idList) {
        for(Serializable id:idList) {
            tfCostobjectMapper.deleteByMainId(id.toString());
            tfContractManagementMapper.deleteById(id);
        }
    }
}
