package org.jeecg.modules.finance.service;

import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.finance.entity.TfTravelCityfee;
import org.jeecg.modules.finance.entity.TfTravelOther;
import org.jeecg.modules.finance.entity.TfTravelAllowance;
import org.jeecg.modules.finance.entity.TfTravelStay;
import org.jeecg.modules.finance.entity.TfTravelTraffic;
import org.jeecg.modules.finance.entity.TfTravelTrip;
import org.jeecg.modules.finance.entity.TfApply;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.system.model.TreeSelectModel;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: 请示
 * @Author: jeecg-boot
 * @Date:   2020-06-21
 * @Version: V1.0
 */
public interface ITfApplyService extends IService<TfApply> {

    /**
     * 添加一对多
     *
     */
    public void saveMain(TfApply tfApply,List<TfTravelCityfee> tfTravelCityfeeList,List<TfTravelOther> tfTravelOtherList,List<TfTravelAllowance> tfTravelAllowanceList,List<TfTravelStay> tfTravelStayList,List<TfTravelTraffic> tfTravelTrafficList,List<TfTravelTrip> tfTravelTripList) ;

    /**
     * 修改一对多
     *
     */
    public void updateMain(TfApply tfApply,List<TfTravelCityfee> tfTravelCityfeeList,List<TfTravelOther> tfTravelOtherList,List<TfTravelAllowance> tfTravelAllowanceList,List<TfTravelStay> tfTravelStayList,List<TfTravelTraffic> tfTravelTrafficList,List<TfTravelTrip> tfTravelTripList);

    /**
     * 删除一对多
     */
    public void delMain (String id);

    /**
     * 批量删除一对多
     */
    public void delBatchMain (Collection<? extends Serializable> idList);

    List<TreeSelectModel> getApplyType(String company, Map<String, String> query);
}
