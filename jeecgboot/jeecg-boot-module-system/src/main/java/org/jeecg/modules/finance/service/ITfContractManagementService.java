package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfContractManagement;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.finance.entity.TfCostobject;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 合同管理
 * @Author: jeecg-boot
 * @Date:   2020-06-10
 * @Version: V1.0
 */
public interface ITfContractManagementService extends IService<TfContractManagement> {

    /**
     * 添加一对多
     *
     */
    public void saveMain(TfContractManagement tfContractManagement, List<TfCostobject> tfCostobjectList) ;

    /**
     * 修改一对多
     *
     */
    public void updateMain(TfContractManagement tfContractManagement,List<TfCostobject> tfCostobjectList);

    /**
     * 删除一对多
     */
    public void delMain (String id);

    /**
     * 批量删除一对多
     */
    public void delBatchMain (Collection<? extends Serializable> idList);

}
