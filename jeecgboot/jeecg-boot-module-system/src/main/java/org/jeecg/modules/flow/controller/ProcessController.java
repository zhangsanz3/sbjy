package org.jeecg.modules.flow.controller;

import java.io.File;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.annotation.TableName;

import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.ReflectHelper;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.common.util.UUIDGenerator;
import org.jeecg.modules.finance.entity.TfReimbursement;
import org.jeecg.modules.finance.service.ActRuTaskService;
import org.jeecg.modules.finance.service.ICommentService;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.finance.service.ITfReimbursementService;
import org.jeecg.modules.flow.entity.ActRuTaskEntity;
import org.jeecg.modules.flow.entity.CommentEntity;
import org.jeecg.modules.flow.entity.FlowInterface;
import org.jeecg.modules.flow.entity.FlowLog;
import org.jeecg.modules.flow.entity.FlowProcess;
import org.jeecg.modules.flow.entity.FlowTask;
import org.jeecg.modules.flow.entity.FlowTaskover;
import org.jeecg.modules.flow.service.IFlowInterfaceService;
import org.jeecg.modules.flow.service.IProcessService;
import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.jeecg.modules.quartz.entity.QuartzJob;
import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.HttpUtil;
import org.jeecg.modules.system.util.JsonUtils;
import org.jeecg.modules.system.util.StringUtil;
import org.jeecgframework.core.util.ApplicationContextUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.BeanUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import cn.hutool.core.bean.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

/**
* @Description: 工作流接口
* @Author: jeecg-boot
* @Date:   2020-05-19
* @Version: V1.0
*/
@Api(tags="工作流使用接口")
@RestController
@RequestMapping("/flow/process")
@Slf4j
public class ProcessController {
	@Autowired
	private IFlowInterfaceService flowInterfaceService;
	@Autowired
	private IProcessService processService;
	@Autowired
	private IFinanceService financeService;
	@Autowired
	private ITfReimbursementService tfReimbursementService;
	@Autowired
	private ActRuTaskService actRuTaskService;
	@Autowired
	private ICommentService commentService;
	
	@Value(value = "${jeecg.path.upload}")
	private String uploadpath;
	/**
	 * 分页列表查询
	 *
	 * @param flowInterface
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "工作流接口-启动")
	@ApiOperation(value="工作流接口-启动", notes="工作流接口-启动")
	@GetMapping(value = "/doStart")
	public Result<?> doStart(HttpServletRequest request,FlowInterface flowInterface) {
		String message = "发起成功";
		try {
			String id = request.getParameter("id");
			String processKey = request.getParameter("processKey");
			String bsncode = request.getParameter("bsncode");
			if(processKey.indexOf("settlement")!=-1&&processKey.indexOf("settlement")!=0&&processKey.indexOf("settlementgc")==-1) {
				int xs = processKey.indexOf("settlement");//销售类/管理类去掉类型
				processKey = processKey.substring(0,xs+12);
				System.out.println("------------------"+processKey);
			}
			flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, processKey).eq(FlowInterface::getBsnCode, bsncode));
			if(flowInterface==null) {
				return Result.error("未找到审批流程，请联系管理员！");
			}
			//判断是否发起
			try{
				Class clazz = Class.forName(flowInterface.getProcessEntity());
				Map map = queryEntity(clazz, id);
				String flowstatus = map.get("flowstatus").toString();
				if(flowstatus.equals(Constants.FLOWABLE_PASS)){
					return Result.ok();
				}
			}catch (Exception e){
				e.printStackTrace();
			}
//			flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, processKey));
			message = processService.doStart(request,flowInterface);
		} catch (Exception e) {
			e.printStackTrace();
			message = "未知错误，启动失败，请联系管理员！";
			return Result.error(message);
		}
		return Result.ok();
	}
	
	
	/**
	 * 分页列表查询
	 *
	 * @param flowInterface
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "工作流接口-流程上传")
	@ApiOperation(value="工作流接口-流程上传", notes="工作流接口-流程上传")
	@PostMapping(value = "/upload")
	public Result<?> upload(HttpServletRequest request,@RequestBody FlowProcess flowProcess) {
		String message = "添加成功";
		try {
			String flowname = flowProcess.getFlowname();
			String flowtype = flowProcess.getFlowtype();
			String filepath = flowProcess.getFlowpath();
			String ctxPath = uploadpath;
			String filename = filepath.substring(filepath.indexOf("/"));
			filename = filename.substring(1,filename.indexOf("."))+filename.substring(filename.indexOf(".", filename.indexOf(".")+1));
			String url =  ctxPath + File.separator + filepath + File.separator;
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("category", flowtype);
			map.put("name", flowname);
			map.put("url", url);
			map.put("filename", filename);
			FlowInterface flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey,"upload"));
			String result = HttpUtil.getData(request, JsonUtils.toJson(map), flowInterface);
			result = result.replaceAll("null", " ");
			JSONObject data = JSONObject.fromObject(result);
			int status = data.optInt("status");
			if (status != 0) {
				message = "删除失败";
			}
		} catch (Exception e) {
			message = "删除失败";
			
		}
		return Result.ok(message);
	}
	
	
	/**
	 * 分页列表查询
	 *
	 * @param flowInterface
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "工作流接口-待审批")
	@ApiOperation(value="工作流接口-待审批", notes="工作流接口-待审批")
	@GetMapping(value = "/tasklist")
	public Result<?> datagrid(HttpServletRequest request,@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
			   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletResponse response) {
		Map<String, Object> map = new HashMap<String, Object>();//flowableDataGirdPage(dataGrid);// 分页
		map.put("page", pageNo);
		map.put("rows", pageSize);
		map.put("sort", "startTime");
		map.put("order", "desc");
		String bsncode = request.getParameter("bsncode");
		String starter = request.getParameter("starter");
		// String queryTime = request.getParameter("queryTime");
		if (StringUtil.isNotEmpty(bsncode)) {
			map.put("bsncode", bsncode);
		}
		if (StringUtil.isNotEmpty(starter)) {
			map.put("starter", starter);
		}
		// 自定义追加查询条件
		String query_createDate_begin = request.getParameter("startTime");
		String query_createDate_end = request.getParameter("startTime_end2");
		if (StringUtil.isNotEmpty(query_createDate_begin)) {
			Date begin = DateUtils.str2Date(query_createDate_begin, DateUtils.yyyymmddhhmmss.get());
			map.put("startTime", begin);
		}
		if (StringUtil.isNotEmpty(query_createDate_end)) {
			Date end = DateUtils.str2Date(query_createDate_end, DateUtils.yyyymmddhhmmss.get());
			map.put("startTime_end2", end);
		}
		FlowInterface flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey,"taskType"));
		String result = HttpUtil.getData(request, JsonUtils.toJson(map), flowInterface);
		List<Object> res = new ArrayList<Object>();
		Page ip =  new Page();
		try {
			JSONObject data = JSONObject.fromObject(result);
			int status = data.optInt("respCode");
			int totals = data.optInt("totals");
			Object d = data.get("data");
			JSONObject data2 = JSONObject.fromObject(d);
			if (status == 0) {
				List tspl = data2.getJSONArray("rows");
				for (Object object : tspl) {
					JSONObject tmp = JSONObject.fromObject(object);
					//JsonUtils.toJson(object)
					List tmplist = tmp.getJSONArray("vi");
					for (Object obj : tmplist) {
						JSONObject tmpo = JSONObject.fromObject(obj);
						String tmpname  = tmpo.getString("name");
						if(tmpname.equals("money")) {
							try {
								
								String dbvalue = tmpo.getString("dbValue");
								Double db = 0d;
								if(dbvalue!=null&&!dbvalue.equals("null")&&!dbvalue.equals("--")) {
									db = tmpo.getDouble("dbValue");
								}
								if(db!=null && db !=0) {
									tmp.put(tmpname, tmpo.getDouble("dbValue"));
								}else {
									tmp.put(tmpname, 0.00+tmpo.getLong("textValue"));
								}
							} catch (Exception e) {
								// TODO: handle exception
								tmp.put("money","0");
							}
						}else {
							tmp.put(tmpname, tmpo.get("textValue"));
						}
					}
					Object o = JsonUtils.fromJsonToObject(JsonUtils.toJson(tmp),FlowTask.class);
					res.add(o);
				}
				if (tspl.size() == 0) {
					totals = 0;
				}
			}
			ip.setTotal(totals);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		//BeanUtils.mapsToBeans(res,FlowTask.class);
		ip.setRecords(res);
		return Result.ok(ip);
		// flowableDataGridResult(, dataGrid, response);
	}
	

	/**
	 * 分页列表查询
	 *
	 * @param flowInterface
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "工作流接口-已审批")
	@ApiOperation(value="工作流接口-已审批", notes="工作流接口-已审批")
	@GetMapping(value = "/taskOverDatagrid")
	public Result<?> taskOverDatagrid(HttpServletRequest request,@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
			   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletResponse response) {
		String starter = request.getParameter("starter");// 发起人
		String bsncode = request.getParameter("bsncode");
		String endtime_begin1 = request.getParameter("startTime_begin1");
		String endtime_end2 = request.getParameter("startTime_end2");
		Map<String, Object> map =new HashMap<String, Object>();// 分页
		map.put("starter", starter);
		map.put("bsncode", bsncode);
		map.put("end1", endtime_begin1);
		map.put("end2", endtime_end2);
		map.put("page", pageNo);
		map.put("rows", pageSize);
		map.put("sort", "startTime");
		map.put("order", "desc");
		FlowInterface flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey,"taskoverlist"));
		String result = HttpUtil.getData(request, JsonUtils.toJson(map), flowInterface);
		// JSONArray json = JsonUtils.object2Json(response);
		// result = "[" +result +"]";
		result = result.replace("\"\"", "00000000").replace("null", "00000000");
		JSONObject data = JSONObject.fromObject(result);
		int status = data.optInt("respCode");
		int totals = data.optInt("totals");
		Object d = data.get("data");
		JSONObject data2 = JSONObject.fromObject(d);
		List<Object> res = new ArrayList<Object>();
		if (status == 0) {
			List tspl = data2.getJSONArray("rows");
			for (Object object : tspl) {
				JSONObject tmp = JSONObject.fromObject(object);
				List tmplist = null;
				try {
					tmplist = tmp.getJSONArray("vi");
					tmp.remove("vi");
				} catch (Exception e) {
					continue;
				}
				for (Object obj : tmplist) {
					JSONObject tmpo = JSONObject.fromObject(obj);
					Object o = tmpo.get("textValue");
					tmp.put(tmpo.get("name"), o);
				}
				Object o = JsonUtils.fromJsonToObject(JsonUtils.toJson(tmp),FlowTaskover.class);
				res.add(o);
			}
			System.err.println(res);
		}
		Page ip =  new Page();
		ip.setRecords(res);
		ip.setTotal(totals);
		return Result.ok(ip);
	}
	
	
	/**
	 * 外部用户临时表列表 页面跳转
	 * 
	 * @return
	 */
	@AutoLog(value = "工作流接口-流程列表")
	@ApiOperation(value="工作流接口-流程列表", notes="工作流接口-流程列表")
	@GetMapping(value = "/listViewDatagrid")
	public Result<?> listViewDatagrid(HttpServletRequest request,@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
			   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletResponse response) {
		Map<String, Object> map =new HashMap<String, Object>();// 分页
		map.put("page", pageNo);
		map.put("rows", pageSize);
		map.put("sort", "startTime");
		map.put("order", "desc");
		System.out.println("========");
		FlowInterface flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey,"listView"));
		String result = HttpUtil.getData(request, JsonUtils.toJson(map), flowInterface);
		result = result.replaceAll("null", "0");
		System.out.println("result=="+result);
		
		JSONObject data = JSONObject.fromObject(result); 
		int status = data.optInt("respCode"); 
		int totals = data.optInt("totals"); 
		Object d = data.get("data");
		JSONObject data2 = JSONObject.fromObject(d);
		if(status == 0){
			List tspl = data2.getJSONArray("rows");
			Page ip =  new Page();
			ip.setRecords(tspl);
			ip.setTotal(tspl.size());
			
			return Result.ok(ip);
		}
		return Result.ok();
	}
	
	/**
	 * 外部用户临时表列表 页面跳转
	 * 
	 * @return
	 */

	@AutoLog(value = "工作流接口-流程列表")
	@ApiOperation(value="工作流接口-流程列表", notes="工作流接口-流程列表")
	@GetMapping(value = "/image")
	public Result<?> showActivityedimageDetailPage(HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("taskId", request.getParameter("taskId"));
		FlowInterface flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, "showActivityedimageDetailPage"));
		String result = HttpUtil.getData(request, JsonUtils.toJson(map), flowInterface);
		result = "data:image/jpeg;base64," + result;
		//request.setAttribute("src", result);
		return Result.ok(result);
	}
	/**
	 * 工作流程查看
	 * 
	 * @return
	 */
	
	@AutoLog(value = "工作流接口-流程列表")
	@ApiOperation(value="工作流接口-流程列表", notes="工作流接口-流程列表")
	@GetMapping(value = "/define")
	public Result<?> define(HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("processkey", request.getParameter("processkey"));
		map.put("version", request.getParameter("version"));
		FlowInterface flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, "process"));
		String result = HttpUtil.getData(request, JsonUtils.toJson(map), flowInterface);
		result = "data:image/jpeg;base64," + result;
		//request.setAttribute("src", result);
		return Result.ok(result);
	}
	@Autowired
	private IFlowPositionUserService flowPositionUserService;
	
	@AutoLog(value = "工作流接口-审批")
	@ApiOperation(value="工作流接口-审批", notes="工作流接口-审批")
	@PostMapping(value = "/complete")
	public  Result<?> complete(HttpServletRequest request,@RequestBody JSONObject json) {
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("taskId", json.get("taskid"));
		map.put("ceoconfirm", json.get("ceoconfirm"));
		map.put("message", json.get("message"));
		map.put("type", json.get("type"));
		map.put("money",json.get("money"));
		
		String typeDan = json.get("type")+"";
		/*
		 * 单点打回逻辑
		 * 1.修改当前task 改suspension state 为 7,已单点打回，等待starter重新发起
		 * 2.添加comment 记录单点打回日志
		 * 3.修改业务单状态为5 
		 * 4.starter重新发起：添加comment，修改task suspension state 为1；修改业务单 状态为审核中。
		 */
		if(typeDan!=null && typeDan.equals("7")) {//单点打回
			String flowkey = json.getString("flowkey");
			String bsncode = json.getString("bsncode");
			String id = json.getString("processKey");
			ActRuTaskEntity task =  actRuTaskService.getById((String)json.get("taskid"));//.getOne(new LambdaQueryWrapper<ActRuTaskEntity>().eq(ActRuTaskEntity::getId_, json.get("taskid")));			
			net.sf.json.JSONObject data =  new JSONObject();
			data.put("flowid", task.getProcInstId());
			
			FlowInterface flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, flowkey).eq(FlowInterface::getBsnCode, bsncode));
			
			AfterMethod(flowInterface, request, data,id, flowInterface.getProcessEntity());//修改制单状态
			task.setSuspensionState(2);
			actRuTaskService.saveOrUpdate(task);
			CommentEntity comment = new CommentEntity();
			comment.setUserId_(JwtUtil.getUserNameByToken(request));
			comment.setMessage_("9");//7已经被占用 9 单点打回，8 重新提交
			comment.setFullMsg_((String)json.get("message"));
			comment.setTime_(new Date());
			comment.setType_(task.getName());
			comment.setProcInstId_(task.getProcInstId());
			comment.setId(UUIDGenerator.generate());
			commentService.save(comment);
			
			return Result.ok();
		}
		
		FlowInterface flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, "complete"));
		
		String company = request.getParameter("company");//根据公司id查找流程人员
		if(StringUtil.isNotEmpty(company)) {
			List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(company);
			for (Map<String, Object> map2 : maps) {
				map.put((String)map2.get("roleCode"), map2.get("userName"));
			}
		}
		String result = HttpUtil.getData(request, JsonUtils.toJson(map), flowInterface);
		request.setAttribute("result", result.replace("null", ""));
		JSONObject data = JSONObject.fromObject(result);
		int status = data.optInt("respCode"); 
		if (status == 0) {
			String type = json.getString("type");
			if(type.equals("4")) {//制单人调降金额
				String bsnid = json.getString("processKey");
				TfReimbursement tfReimbursementEntity = tfReimbursementService.getById(bsnid);
				if(tfReimbursementEntity==null) {
					return Result.error("未找到对应数据");
				}
				tfReimbursementEntity.setTfrAmount(new BigDecimal(json.getDouble("money")));
				tfReimbursementService.saveOrUpdate(tfReimbursementEntity);
			}
			return Result.ok();
		}else {
			return  Result.error("审批失败，请联系管理员");
		}
	
	}
	
	private void AfterMethod(FlowInterface flowableInterface, HttpServletRequest request, JSONObject data,String id,String entity) {
		String AfterMethod = flowableInterface.getStartingMethod() + "After";
		Object obj = ApplicationContextUtil.getContext().getBean(flowableInterface.getStartingClass());
		Method m = null;
		try {
			data.put("status", Constants.FLOWABLE_DANDIAN);
			m = obj.getClass().getDeclaredMethod(AfterMethod, HttpServletRequest.class, JSONObject.class,String.class,String.class);
			m.invoke(obj, request, data,id,entity);
		} catch (NoSuchMethodException e) {
			log.info("无执行方法" + e.getMessage());
		} catch (Exception e) {
			log.info("反射=>invoke==>失败" + e.getMessage());
		}

	}
	@AutoLog(value = "工作流接口-单据详情")
	@ApiOperation(value="工作流接口-单据详情", notes="工作流接口-单据详情")
	@GetMapping(value = "/detail")
	public  Result<?> detail(HttpServletRequest request) {
		String processFormkey = request.getParameter("processFormkey");
		String clazz = processFormkey.substring(0,processFormkey.indexOf("_"));
		String id = processFormkey.substring(processFormkey.indexOf("_")+1);
		Object obj = ApplicationContextUtil.getContext().getBean("leaveFlowController");
		Object result = null;
		Method m = null;
		try {
			m = obj.getClass().getDeclaredMethod("getConfirmDetail", HttpServletRequest.class,String.class);
			result = (Object) m.invoke(obj, request,id);
			return Result.ok(result);
		} catch (NoSuchMethodException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return  Result.error("审批失败，请联系管理员");
	
	}
	
	/**
	 * 审批日志列表
	 * 
	 * @return
	 */
	@AutoLog(value = "工作流接口-审批日志")
	@ApiOperation(value="工作流接口-审批日志", notes="工作流接口-审批日志")
	@GetMapping(value = "/commentListDatagrid")
	public Result<?> commentListDatagrid(HttpServletRequest request,@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
			   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletResponse response) {
		Map<String, Object> map =new HashMap<String, Object>();// 分页
		map.put("page", pageNo);
		map.put("rows", pageSize);
		map.put("sort", "");
		map.put("order", "");
		String processId = request.getParameter("flowid");
		map.put("processId", processId);
		FlowInterface flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, "historyLog"));
		String result = HttpUtil.getData(request, JsonUtils.toJson(map), flowInterface);
		
		JSONObject data = JSONObject.fromObject(result); 
		int status = data.optInt("respCode"); 
		int totals = data.optInt("totals"); 
		Object d = data.get("data");
		JSONObject data2 = JSONObject.fromObject(d);
		if(status == 0){
			List tspl = data2.getJSONArray("rows");
			List<Object> res = new ArrayList<Object>();
			for (Object object : tspl) {
				JSONObject tmpo = JSONObject.fromObject(object);
				Object o = JsonUtils.fromJsonToObject(JsonUtils.toJson(tmpo),FlowLog.class);
				res.add(o);
			}
			Page ip =  new Page();
			ip.setRecords(res);
			ip.setTotal(tspl.size());
			return Result.ok(ip);
		}
		
		return Result.error("查询异常");
	}
	
	@AutoLog(value = "工作流接口-撤销接口")
	@ApiOperation(value="工作流接口-撤销接口", notes="工作流接口-撤销接口")
	@GetMapping(value = "/callback")
	public Result<?> callback(HttpServletRequest request) {
		try {
			processService.callback(request);
			
		} catch (Exception e) {
			return  Result.error("审批失败，请联系管理员");
		}
		return Result.ok("撤销成功");
	}

	@AutoLog(value = "processFormkey获取实体数据")
	@ApiOperation(value="processFormkey获取数据获取数据", notes="processFormkey获取数据获取数据")
	@GetMapping(value = "/getDataByprocessFormkey")
	public Result<?> getDataByprocessFormkey(@RequestParam(name="processFormkey",required=true) String processFormkey) {
		try {
			String []  arr = processFormkey.split("_");
			Class calzz = Class.forName(arr[0]);
			Map obj = queryEntity(calzz, arr[1]);
			return Result.ok(obj);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return Result.ok("撤销成功");
	}

	private Map queryEntity(Class calzz, String id){
		TableName tabname = (TableName)calzz.getAnnotation(TableName.class);
		String tab = tabname.value();
		id = "'" + id + "'";
		Map obj = financeService.queryEntity(tab,id);
		return obj;
	}
}
