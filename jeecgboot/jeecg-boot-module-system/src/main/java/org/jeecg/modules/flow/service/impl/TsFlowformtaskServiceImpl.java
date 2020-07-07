package org.jeecg.modules.flow.service.impl;

import java.lang.reflect.Method;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;

import org.jeecg.common.api.vo.Result;
import org.jeecg.common.util.ReflectHelper;
import org.jeecg.modules.flow.entity.FlowInterface;
import org.jeecg.modules.flow.entity.TsFlowformtask;
import org.jeecg.modules.flow.mapper.TsFlowformtaskMapper;
import org.jeecg.modules.flow.service.IFlowInterfaceService;
import org.jeecg.modules.flow.service.ITsFlowformtaskService;
import org.jeecg.modules.system.util.StringUtil;
import org.jeecgframework.core.util.ApplicationContextUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: ts_flowformtask
 * @Author: jeecg-boot
 * @Date:   2020-06-13
 * @Version: V1.0
 */
@Service
public class TsFlowformtaskServiceImpl extends ServiceImpl<TsFlowformtaskMapper, TsFlowformtask> implements ITsFlowformtaskService {
	@Autowired
	private IFlowInterfaceService flowInterfaceService;
	
	@Override
	@Transactional
	public void flowFormSynchroniz(TsFlowformtask tsFlowformtaskEntity) throws Exception {
		try {
			String msg = "审批任务完美结束";
			tsFlowformtaskEntity.setTsfRunning("1");
			saveOrUpdate(tsFlowformtaskEntity);
			String processkey = tsFlowformtaskEntity.getTsfProcesskey();
			String bsncode = tsFlowformtaskEntity.getTsfBsncode();
			FlowInterface doStartTnterface = new FlowInterface();
			if(StringUtil.isEmpty(bsncode)) {
				doStartTnterface= flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, processkey));
			}else {
				doStartTnterface= flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, processkey).eq(FlowInterface::getBsnCode, bsncode));
			}
			String BrforMethod = doStartTnterface.getStartingMethod() + "Over";
			Object obj = ApplicationContextUtil.getContext().getBean(doStartTnterface.getStartingClass());
			Method m = null;
			try {
				//有结束方法执行私有结束方法
				m = obj.getClass().getDeclaredMethod(BrforMethod, String.class);
				msg = (String) m.invoke(obj, tsFlowformtaskEntity.getTsfId());
			} catch (NoSuchMethodException e) {
				//e.printStackTrace();
				//无结束方法，执行制单状态更新
				String edit = "updatestatus";
				Object cloneObj = null;
				try {
					Class obj2 = Class.forName(doStartTnterface.getProcessEntity());
					cloneObj = obj2.newInstance();
					ReflectHelper reflectHelper = new ReflectHelper(cloneObj);
					reflectHelper.setMethodValue("id", tsFlowformtaskEntity.getTsfId());
					reflectHelper.setMethodValue("flowstatus", tsFlowformtaskEntity.getTsfStatus());
					m = obj.getClass().getDeclaredMethod(edit, obj2);
					Result r = (Result)m.invoke(obj, cloneObj);
				} catch (Exception em) {
					em.printStackTrace();
					throw new RuntimeException(em);
				}
			} catch (Exception e) {
				e.printStackTrace();
				msg = e.getCause().getMessage();
				throw new RuntimeException(msg);
			}			
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
	}
}
