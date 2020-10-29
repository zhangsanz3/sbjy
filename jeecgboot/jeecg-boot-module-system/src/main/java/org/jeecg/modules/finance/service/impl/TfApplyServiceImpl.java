package org.jeecg.modules.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.apache.ibatis.annotations.Param;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.entity.TfApply;
import org.jeecg.modules.finance.entity.TfTravelCityfee;
import org.jeecg.modules.finance.entity.TfTravelOther;
import org.jeecg.modules.finance.entity.TfTravelAllowance;
import org.jeecg.modules.finance.entity.TfTravelStay;
import org.jeecg.modules.finance.entity.TfTravelTraffic;
import org.jeecg.modules.finance.entity.TfTravelTrip;
import org.jeecg.modules.finance.mapper.TfTravelCityfeeMapper;
import org.jeecg.modules.finance.mapper.TfTravelOtherMapper;
import org.jeecg.modules.finance.mapper.TfTravelAllowanceMapper;
import org.jeecg.modules.finance.mapper.TfTravelStayMapper;
import org.jeecg.modules.finance.mapper.TfTravelTrafficMapper;
import org.jeecg.modules.finance.mapper.TfTravelTripMapper;
import org.jeecg.modules.finance.mapper.TfApplyMapper;
import org.jeecg.modules.finance.service.ITfApplyService;
import org.jeecg.modules.system.entity.SysCategory;
import org.jeecg.modules.system.model.TreeSelectModel;
import org.jeecg.modules.system.util.Constants;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;
import java.util.Map;

/**
 * @Description: 请示
 * @Author: jeecg-boot
 * @Date:   2020-06-21
 * @Version: V1.0
 */
@Service
public class TfApplyServiceImpl extends ServiceImpl<TfApplyMapper, TfApply> implements ITfApplyService {

    @Autowired
    private TfApplyMapper tfApplyMapper;
    @Autowired
    private TfTravelCityfeeMapper tfTravelCityfeeMapper;
    @Autowired
    private TfTravelOtherMapper tfTravelOtherMapper;
    @Autowired
    private TfTravelAllowanceMapper tfTravelAllowanceMapper;
    @Autowired
    private TfTravelStayMapper tfTravelStayMapper;
    @Autowired
    private TfTravelTrafficMapper tfTravelTrafficMapper;
    @Autowired
    private TfTravelTripMapper tfTravelTripMapper;

    @Override
    @Transactional
    public void saveMain(TfApply tfApply, List<TfTravelCityfee> tfTravelCityfeeList,List<TfTravelOther> tfTravelOtherList,List<TfTravelAllowance> tfTravelAllowanceList,List<TfTravelStay> tfTravelStayList,List<TfTravelTraffic> tfTravelTrafficList,List<TfTravelTrip> tfTravelTripList) {
        tfApplyMapper.insert(tfApply);
        if(tfTravelCityfeeList!=null && tfTravelCityfeeList.size()>0) {
            for(TfTravelCityfee entity:tfTravelCityfeeList) {
                //外键设置
                entity.setTftcRid(tfApply.getId());
                tfTravelCityfeeMapper.insert(entity);
            }
        }
        if(tfTravelOtherList!=null && tfTravelOtherList.size()>0) {
            for(TfTravelOther entity:tfTravelOtherList) {
                //外键设置
                entity.setTftoRid(tfApply.getId());
                tfTravelOtherMapper.insert(entity);
            }
        }
        if(tfTravelAllowanceList!=null && tfTravelAllowanceList.size()>0) {
            for(TfTravelAllowance entity:tfTravelAllowanceList) {
                //外键设置
                entity.setTftaRid(tfApply.getId());
                tfTravelAllowanceMapper.insert(entity);
            }
        }
        if(tfTravelStayList!=null && tfTravelStayList.size()>0) {
            for(TfTravelStay entity:tfTravelStayList) {
                //外键设置
                entity.setTftsRid(tfApply.getId());
                tfTravelStayMapper.insert(entity);
            }
        }
        if(tfTravelTrafficList!=null && tfTravelTrafficList.size()>0) {
            for(TfTravelTraffic entity:tfTravelTrafficList) {
                //外键设置
                entity.setTfttRid(tfApply.getId());
                tfTravelTrafficMapper.insert(entity);
            }
        }
        if(tfTravelTripList!=null && tfTravelTripList.size()>0) {
            for(TfTravelTrip entity:tfTravelTripList) {
                //外键设置
                entity.setTfttId(tfApply.getId());
                tfTravelTripMapper.insert(entity);
            }
        }
    }

    @Override
    @Transactional
    public void updateMain(TfApply tfApply,List<TfTravelCityfee> tfTravelCityfeeList,List<TfTravelOther> tfTravelOtherList,List<TfTravelAllowance> tfTravelAllowanceList,List<TfTravelStay> tfTravelStayList,List<TfTravelTraffic> tfTravelTrafficList,List<TfTravelTrip> tfTravelTripList) {
        tfApplyMapper.updateById(tfApply);

        //1.先删除子表数据
        tfTravelCityfeeMapper.deleteByMainId(tfApply.getId());
        tfTravelOtherMapper.deleteByMainId(tfApply.getId());
        tfTravelAllowanceMapper.deleteByMainId(tfApply.getId());
        tfTravelStayMapper.deleteByMainId(tfApply.getId());
        tfTravelTrafficMapper.deleteByMainId(tfApply.getId());
        tfTravelTripMapper.deleteByMainId(tfApply.getId());

        //2.子表数据重新插入
        if(tfTravelCityfeeList!=null && tfTravelCityfeeList.size()>0) {
            for(TfTravelCityfee entity:tfTravelCityfeeList) {
                //外键设置
                entity.setTftcRid(tfApply.getId());
                tfTravelCityfeeMapper.insert(entity);
            }
        }
        if(tfTravelOtherList!=null && tfTravelOtherList.size()>0) {
            for(TfTravelOther entity:tfTravelOtherList) {
                //外键设置
                entity.setTftoRid(tfApply.getId());
                tfTravelOtherMapper.insert(entity);
            }
        }
        if(tfTravelAllowanceList!=null && tfTravelAllowanceList.size()>0) {
            for(TfTravelAllowance entity:tfTravelAllowanceList) {
                //外键设置
                entity.setTftaRid(tfApply.getId());
                tfTravelAllowanceMapper.insert(entity);
            }
        }
        if(tfTravelStayList!=null && tfTravelStayList.size()>0) {
            for(TfTravelStay entity:tfTravelStayList) {
                //外键设置
                entity.setTftsRid(tfApply.getId());
                tfTravelStayMapper.insert(entity);
            }
        }
        if(tfTravelTrafficList!=null && tfTravelTrafficList.size()>0) {
            for(TfTravelTraffic entity:tfTravelTrafficList) {
                //外键设置
                entity.setTfttRid(tfApply.getId());
                tfTravelTrafficMapper.insert(entity);
            }
        }
        if(tfTravelTripList!=null && tfTravelTripList.size()>0) {
            for(TfTravelTrip entity:tfTravelTripList) {
                //外键设置
                entity.setTfttId(tfApply.getId());
                tfTravelTripMapper.insert(entity);
            }
        }
    }

    @Override
    @Transactional
    public void delMain(String id) {
        tfTravelCityfeeMapper.deleteByMainId(id);
        tfTravelOtherMapper.deleteByMainId(id);
        tfTravelAllowanceMapper.deleteByMainId(id);
        tfTravelStayMapper.deleteByMainId(id);
        tfTravelTrafficMapper.deleteByMainId(id);
        tfTravelTripMapper.deleteByMainId(id);
        tfApplyMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void delBatchMain(Collection<? extends Serializable> idList) {
        for(Serializable id:idList) {
            tfTravelCityfeeMapper.deleteByMainId(id.toString());
            tfTravelOtherMapper.deleteByMainId(id.toString());
            tfTravelAllowanceMapper.deleteByMainId(id.toString());
            tfTravelStayMapper.deleteByMainId(id.toString());
            tfTravelTrafficMapper.deleteByMainId(id.toString());
            tfTravelTripMapper.deleteByMainId(id.toString());
            tfApplyMapper.deleteById(id);
        }
    }


    @Override
    public List<TreeSelectModel> getApplyType(String company, Map<String, String> query) throws JeecgBootException {
        String pid = tfApplyMapper.queryPid(company);
        return tfApplyMapper.queryListByPid(pid, company ,query);
    }

}
