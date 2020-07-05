package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfReimbursement;
import org.jeecg.modules.finance.entity.TfTravelTraffic;
import org.jeecg.modules.finance.entity.TfTravelStay;
import org.jeecg.modules.finance.entity.TfTravelTrip;
import org.jeecg.modules.finance.entity.TfTravelCityfee;
import org.jeecg.modules.finance.entity.TfTravelAllowance;
import org.jeecg.modules.finance.entity.TfTravelOther;
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.mapper.TfTravelTrafficMapper;
import org.jeecg.modules.finance.mapper.TfTravelStayMapper;
import org.jeecg.modules.finance.mapper.TfTravelTripMapper;
import org.jeecg.modules.finance.mapper.TfTravelCityfeeMapper;
import org.jeecg.modules.finance.mapper.TfTravelAllowanceMapper;
import org.jeecg.modules.finance.mapper.TfTravelOtherMapper;
import org.jeecg.modules.finance.mapper.TfCostobjectMapper;
import org.jeecg.modules.finance.mapper.TfReimbursementMapper;
import org.jeecg.modules.finance.service.ITfReimbursementService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 报销
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Service
public class TfReimbursementServiceImpl extends ServiceImpl<TfReimbursementMapper, TfReimbursement> implements ITfReimbursementService {

	@Autowired
	private TfReimbursementMapper tfReimbursementMapper;
	@Autowired
	private TfTravelTrafficMapper tfTravelTrafficMapper;
	@Autowired
	private TfTravelStayMapper tfTravelStayMapper;
	@Autowired
	private TfTravelTripMapper tfTravelTripMapper;
	@Autowired
	private TfTravelCityfeeMapper tfTravelCityfeeMapper;
	@Autowired
	private TfTravelAllowanceMapper tfTravelAllowanceMapper;
	@Autowired
	private TfTravelOtherMapper tfTravelOtherMapper;
	@Autowired
	private TfCostobjectMapper tfCostobjectMapper;
	
	@Override
	@Transactional
	public void saveMain(TfReimbursement tfReimbursement, List<TfTravelTraffic> tfTravelTrafficList,List<TfTravelStay> tfTravelStayList,List<TfTravelTrip> tfTravelTripList,List<TfTravelCityfee> tfTravelCityfeeList,List<TfTravelAllowance> tfTravelAllowanceList,List<TfTravelOther> tfTravelOtherList,List<TfCostobject> tfCostobjectList) {
		tfReimbursementMapper.insert(tfReimbursement);
		if(tfTravelTrafficList!=null && tfTravelTrafficList.size()>0) {
			for(TfTravelTraffic entity:tfTravelTrafficList) {
				//外键设置
				entity.setTfttRid(tfReimbursement.getId());
				tfTravelTrafficMapper.insert(entity);
			}
		}
		if(tfTravelStayList!=null && tfTravelStayList.size()>0) {
			for(TfTravelStay entity:tfTravelStayList) {
				//外键设置
				entity.setTftsRid(tfReimbursement.getId());
				tfTravelStayMapper.insert(entity);
			}
		}
		if(tfTravelTripList!=null && tfTravelTripList.size()>0) {
			for(TfTravelTrip entity:tfTravelTripList) {
				//外键设置
				entity.setTfttId(tfReimbursement.getId());
				tfTravelTripMapper.insert(entity);
			}
		}
		if(tfTravelCityfeeList!=null && tfTravelCityfeeList.size()>0) {
			for(TfTravelCityfee entity:tfTravelCityfeeList) {
				//外键设置
				entity.setTftcRid(tfReimbursement.getId());
				tfTravelCityfeeMapper.insert(entity);
			}
		}
		if(tfTravelAllowanceList!=null && tfTravelAllowanceList.size()>0) {
			for(TfTravelAllowance entity:tfTravelAllowanceList) {
				//外键设置
				entity.setTftaRid(tfReimbursement.getId());
				tfTravelAllowanceMapper.insert(entity);
			}
		}
		if(tfTravelOtherList!=null && tfTravelOtherList.size()>0) {
			for(TfTravelOther entity:tfTravelOtherList) {
				//外键设置
				entity.setTftoRid(tfReimbursement.getId());
				tfTravelOtherMapper.insert(entity);
			}
		}
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfReimbursement.getId());
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(TfReimbursement tfReimbursement,List<TfTravelTraffic> tfTravelTrafficList,List<TfTravelStay> tfTravelStayList,List<TfTravelTrip> tfTravelTripList,List<TfTravelCityfee> tfTravelCityfeeList,List<TfTravelAllowance> tfTravelAllowanceList,List<TfTravelOther> tfTravelOtherList,List<TfCostobject> tfCostobjectList) {
		tfReimbursementMapper.updateById(tfReimbursement);
		
		//1.先删除子表数据
		tfTravelTrafficMapper.deleteByMainId(tfReimbursement.getId());
		tfTravelStayMapper.deleteByMainId(tfReimbursement.getId());
		tfTravelTripMapper.deleteByMainId(tfReimbursement.getId());
		tfTravelCityfeeMapper.deleteByMainId(tfReimbursement.getId());
		tfTravelAllowanceMapper.deleteByMainId(tfReimbursement.getId());
		tfTravelOtherMapper.deleteByMainId(tfReimbursement.getId());
		tfCostobjectMapper.deleteByMainId(tfReimbursement.getId());
		
		//2.子表数据重新插入
		if(tfTravelTrafficList!=null && tfTravelTrafficList.size()>0) {
			for(TfTravelTraffic entity:tfTravelTrafficList) {
				//外键设置
				entity.setTfttRid(tfReimbursement.getId());
				tfTravelTrafficMapper.insert(entity);
			}
		}
		if(tfTravelStayList!=null && tfTravelStayList.size()>0) {
			for(TfTravelStay entity:tfTravelStayList) {
				//外键设置
				entity.setTftsRid(tfReimbursement.getId());
				tfTravelStayMapper.insert(entity);
			}
		}
		if(tfTravelTripList!=null && tfTravelTripList.size()>0) {
			for(TfTravelTrip entity:tfTravelTripList) {
				//外键设置
				entity.setTfttId(tfReimbursement.getId());
				tfTravelTripMapper.insert(entity);
			}
		}
		if(tfTravelCityfeeList!=null && tfTravelCityfeeList.size()>0) {
			for(TfTravelCityfee entity:tfTravelCityfeeList) {
				//外键设置
				entity.setTftcRid(tfReimbursement.getId());
				tfTravelCityfeeMapper.insert(entity);
			}
		}
		if(tfTravelAllowanceList!=null && tfTravelAllowanceList.size()>0) {
			for(TfTravelAllowance entity:tfTravelAllowanceList) {
				//外键设置
				entity.setTftaRid(tfReimbursement.getId());
				tfTravelAllowanceMapper.insert(entity);
			}
		}
		if(tfTravelOtherList!=null && tfTravelOtherList.size()>0) {
			for(TfTravelOther entity:tfTravelOtherList) {
				//外键设置
				entity.setTftoRid(tfReimbursement.getId());
				tfTravelOtherMapper.insert(entity);
			}
		}
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfReimbursement.getId());
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		tfTravelTrafficMapper.deleteByMainId(id);
		tfTravelStayMapper.deleteByMainId(id);
		tfTravelTripMapper.deleteByMainId(id);
		tfTravelCityfeeMapper.deleteByMainId(id);
		tfTravelAllowanceMapper.deleteByMainId(id);
		tfTravelOtherMapper.deleteByMainId(id);
		tfCostobjectMapper.deleteByMainId(id);
		tfReimbursementMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			tfTravelTrafficMapper.deleteByMainId(id.toString());
			tfTravelStayMapper.deleteByMainId(id.toString());
			tfTravelTripMapper.deleteByMainId(id.toString());
			tfTravelCityfeeMapper.deleteByMainId(id.toString());
			tfTravelAllowanceMapper.deleteByMainId(id.toString());
			tfTravelOtherMapper.deleteByMainId(id.toString());
			tfCostobjectMapper.deleteByMainId(id.toString());
			tfReimbursementMapper.deleteById(id);
		}
	}


}
