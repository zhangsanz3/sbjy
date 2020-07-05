package org.jeecg.modules.flow.service;

import org.jeecg.modules.flow.entity.TsFlowformtask;

import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: ts_flowformtask
 * @Author: jeecg-boot
 * @Date:   2020-06-13
 * @Version: V1.0
 */
public interface ITsFlowformtaskService extends IService<TsFlowformtask> {

	void flowFormSynchroniz(TsFlowformtask tsFlowformtaskEntity) throws Exception;
	
}
