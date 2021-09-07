package org.jeecg.modules.finance.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.service.*;
import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.jeecg.modules.system.entity.SysCategory;
import org.jeecg.modules.system.entity.SysDepart;
import org.jeecg.modules.system.model.TreeSelectModel;
import org.jeecg.modules.system.service.ISysCategoryService;
import org.jeecg.modules.system.service.ISysDepartService;
import org.jeecg.modules.system.service.ISysUserDepartService;
import org.jeecg.modules.system.util.BigDecimalUtil;
import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.StringUtil;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.vo.LoginUser;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.vo.TfApplyPage;
import org.jeecg.modules.finance.vo.TfApplyTravelPage;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;

/**
 * @Description: 请示
 * @Author: jeecg-boot
 * @Date:   2020-06-21
 * @Version: V1.0
 */
@Api(tags="请示")
@RestController
@RequestMapping("/finance/tfApply")
@Slf4j
public class TfApplyController {
	@Autowired
	private ITfApplyService tfApplyService;
	@Autowired
	private IFlowPositionUserService flowPositionUserService;
	@Autowired
	private ISysDepartService sysDepartService;
	@Autowired
	private IFinanceService financeService;
	@Autowired
	private ITfTravelCityfeeService tfTravelCityfeeService;
	@Autowired
	private ITfTravelOtherService tfTravelOtherService;
	@Autowired
	private ITfTravelAllowanceService tfTravelAllowanceService;
	@Autowired
	private ITfTravelStayService tfTravelStayService;
	@Autowired
	private ITfTravelTrafficService tfTravelTrafficService;
	@Autowired
	private ITfTravelTripService tfTravelTripService;
	@Autowired
	private ISysUserDepartService sysUserDepartService;
	@Autowired
	private ITfBillmsgService tfBillmsgService;
	@Autowired
	private ITfContractManagementService tfContractManagementService;
	@Autowired
	private ISysCategoryService sysCategoryService;
	/**
	 * 分页列表查询
	 *
	 * @param tfApply
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "请示-分页列表查询")
	@ApiOperation(value="请示-分页列表查询", notes="请示-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfApplyList")
	public Result<?> queryPageList(TfApply tfApply,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfApply> queryWrapper = QueryGenerator.initQueryWrapper(tfApply, req.getParameterMap());
		queryWrapper.orderByDesc("company","tfa_applytype","urgent","create_time","tfa_num");
		Page<TfApply> page = new Page<TfApply>(pageNo, pageSize);
		IPage<TfApply> pageList = tfApplyService.page(page, queryWrapper);
		return Result.ok(pageList);
	}

	/**
	 *   添加
	 *
	 * @param tfApplyPage
	 * @return
	 */
	@AutoLog(value = "请示-添加")
	@ApiOperation(value="请示-添加", notes="请示-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfApplyPage tfApplyPage) {
		tfApplyPage.setCurrentYear(LocalDate.now().getYear()+"");
		TfApply tfApply = new TfApply();
		BeanUtils.copyProperties(tfApplyPage, tfApply);
		tfApply.setTfaNum(createNum(tfApply.getCompany(),tfApply.getBsncode()));
		tfApply.setFlowkey(financeService.getFlowKey(tfApply.getCompany(), financeService.getApplyOneType(tfApply.getTfaApplytype()), tfApply.getBsncode(), financeService.isoutplan(tfApply.getTfaPlan())));
		tfApplyService.saveMain(tfApply, tfApplyPage.getTfTravelCityfeeList(),tfApplyPage.getTfTravelOtherList(),tfApplyPage.getTfTravelAllowanceList(),tfApplyPage.getTfTravelStayList(),tfApplyPage.getTfTravelTrafficList(),tfApplyPage.getTfTravelTripList());
		if(Constants.IS_TEST){test(tfApply);}
		return Result.ok("添加成功！");
	}

	private void test(TfApply tfApply) {
		tfApply.setFlowstatus(Constants.FLOWABLE_PASS);
		tfApplyService.updateById(tfApply);
		updatestatus(tfApply);
	}

	/**
	 * realedit
	 * @param tfApplyPage
	 * @return
	 */
	@AutoLog(value = "请示-编辑")
	@ApiOperation(value="请示-编辑", notes="请示-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfApplyPage tfApplyPage) {
		TfApply tfApplyEntity = tfApplyService.getById(tfApplyPage.getId());
		TfApply tfApply = new TfApply();
		BeanUtils.copyProperties(tfApplyPage, tfApply);
		if(tfApplyEntity==null) {
			return Result.error("未找到对应数据");
		}
		if(tfApply.getFlowstatus().equals(Constants.FLOWABLE_DRAFT)){
			if(StringUtils.isNotEmpty(tfApply.getTfaApplytype())) {
				tfApply.setFlowkey(financeService.getFlowKey(tfApply.getCompany(), financeService.getApplyOneType(tfApply.getTfaApplytype()), tfApply.getBsncode(), financeService.isoutplan(tfApply.getTfaPlan())));
			}
		}
		tfApplyService.updateMain(tfApply, tfApplyPage.getTfTravelCityfeeList(),tfApplyPage.getTfTravelOtherList(),tfApplyPage.getTfTravelAllowanceList(),tfApplyPage.getTfTravelStayList(),tfApplyPage.getTfTravelTrafficList(),tfApplyPage.getTfTravelTripList());
		tfApplyService.updateById(tfApply);
		return Result.ok("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "请示-通过id删除")
	@ApiOperation(value="请示-通过id删除", notes="请示-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfApplyService.delMain(id);
		return Result.ok("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "请示-批量删除")
	@ApiOperation(value="请示-批量删除", notes="请示-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfApplyService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "请示-通过id查询")
	@ApiOperation(value="请示-通过id查询", notes="请示-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		if(StringUtil.isNotEmpty(id)) {
			id = id.substring(id.indexOf("_")+1);
		}
		TfApply tfApply = tfApplyService.getById(id);
		if(tfApply==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfApply);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "市内交通费通过主表ID查询")
	@ApiOperation(value="市内交通费主表ID查询", notes="市内交通费-通主表ID查询")
	@GetMapping(value = "/queryTfTravelCityfeeByMainId")
	public Result<?> queryTfTravelCityfeeListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfTravelCityfee> tfTravelCityfeeList = tfTravelCityfeeService.selectByMainId(id);
		return Result.ok(tfTravelCityfeeList);
	}
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "差旅其他事项通过主表ID查询")
	@ApiOperation(value="差旅其他事项主表ID查询", notes="差旅其他事项-通主表ID查询")
	@GetMapping(value = "/queryTfTravelOtherByMainId")
	public Result<?> queryTfTravelOtherListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfTravelOther> tfTravelOtherList = tfTravelOtherService.selectByMainId(id);
		return Result.ok(tfTravelOtherList);
	}
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "出差补贴通过主表ID查询")
	@ApiOperation(value="出差补贴主表ID查询", notes="出差补贴-通主表ID查询")
	@GetMapping(value = "/queryTfTravelAllowanceByMainId")
	public Result<?> queryTfTravelAllowanceListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfTravelAllowance> tfTravelAllowanceList = tfTravelAllowanceService.selectByMainId(id);
		return Result.ok(tfTravelAllowanceList);
	}
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "住宿通过主表ID查询")
	@ApiOperation(value="住宿主表ID查询", notes="住宿-通主表ID查询")
	@GetMapping(value = "/queryTfTravelStayByMainId")
	public Result<?> queryTfTravelStayListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfTravelStay> tfTravelStayList = tfTravelStayService.selectByMainId(id);
		return Result.ok(tfTravelStayList);
	}
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "交通费通过主表ID查询")
	@ApiOperation(value="交通费主表ID查询", notes="交通费-通主表ID查询")
	@GetMapping(value = "/queryTfTravelTrafficByMainId")
	public Result<?> queryTfTravelTrafficListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfTravelTraffic> tfTravelTrafficList = tfTravelTrafficService.selectByMainId(id);
		return Result.ok(tfTravelTrafficList);
	}
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "差旅行程通过主表ID查询")
	@ApiOperation(value="差旅行程主表ID查询", notes="差旅行程-通主表ID查询")
	@GetMapping(value = "/queryTfTravelTripByMainId")
	public Result<?> queryTfTravelTripListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfTravelTrip> tfTravelTripList = tfTravelTripService.selectByMainId(id);
		return Result.ok(tfTravelTripList);
	}

	@AutoLog(value = "是否允许报销发起")
	@ApiOperation(value="是否允许报销发起", notes="是否允许报销发起")
	@GetMapping(value = "/queryAllowByNum")
	public Result<?> queryAllowByNum(@RequestParam(name="applynum",required=true) String applynum,
									 @RequestParam(name="contractnum",required=true) String contractnum) {
		if(StringUtil.isNotEmpty(applynum)){
			TfApply apply = financeService.getApplyByNum(applynum);
			if (apply == null) {
				return Result.error("未找到对应数据");
			}
			if(StringUtil.isNotEmpty(apply.getTfaHascontract()) && apply.getTfaHascontract().equals(Constants.Y)){
				//查询合同
				TfContract contract = financeService.getContractByApplyNum(applynum);
				if(contract == null){
					return Result.error("请填写合同审批完成");
				}
				if(!contract.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
					return Result.error("合同单未审批完成!");
				}
			}
			return Result.ok(apply);
		}
		if(StringUtil.isNotEmpty(contractnum)){
			TfContract contract = financeService.getContractByNum(contractnum);
			if (contract == null) {
				return Result.error("未找到对应数据");
			}
			if(!contract.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
				return Result.error("合同单未审批完成!");
			}
			return Result.ok(contract);
		}
		return Result.error("请填写请示编号或者合同编号");
	}

	@AutoLog(value = "通过请示编号查询信息")
	@ApiOperation(value="通过请示编号查询信息", notes="通过请示编号查询信息")
	@GetMapping(value = "/querryApply")
	public Result<?> querryApply(@RequestParam(name="applynum",required=true) String applynum){
		TfApply apply = financeService.getApplyByNum(applynum);
		if(apply==null || !apply.getFlowstatus().equals(Constants.FLOWABLE_PASS)) {
			return Result.error("未找到对应数据");
		}
		Map<String,Object> resultMap = new HashMap<>();
		TfContract contract = financeService.getContractByApplyNum(applynum);
		resultMap.put("apply", apply);
		resultMap.put("contract", contract);
		return Result.ok(resultMap);
	}

	@AutoLog(value = "通过合同编号查询请示信息")
	@ApiOperation(value="通过合同编号查询请示编号", notes="通过合同编号查询请示编号")
	@GetMapping(value = "/queryContract")
	public Result<?> queryContract(@RequestParam(name="contractnum",required=true) String contractnum){
		String applynum = financeService.getApplyNumByContractNum(contractnum);
		return Result.ok(applynum);
	}

	/**
	 * 依据请示编号获取请示信息
	 */
	@AutoLog(value = "通过请示编号查询信息")
	@ApiOperation(value="通过请示编号查询信息", notes="通过请示编号查询信息")
	@GetMapping(value = "/queryByApplyNum")
	public Result<?> queryByApplyNum(@RequestParam(name="applynum",required=true) String applynum,
									 @RequestParam(name="hasContract",required=false) String hasContract,
									 @RequestParam(name="contractid",required=false) String contractid,
									 @RequestParam(name="needchack",required=false) String needchack) {
		QueryWrapper<TfApply> wrapper = new QueryWrapper<TfApply>();
		wrapper.eq("tfa_num",applynum);
		TfApply apply = tfApplyService.getOne(wrapper);
		if(apply==null) {
			return Result.error("未找到对应数据");
		}
		QueryWrapper<TfContractManagement> contractQueryWrapper = new QueryWrapper<TfContractManagement>();
		contractQueryWrapper.eq("tfcm_applynum",applynum);
		List<TfContractManagement> contracts = tfContractManagementService .list(contractQueryWrapper);
		//判断是否含有合同
		if(StringUtil.isNotEmpty(hasContract)){
			if(contracts.size() == 1){
				if(!contracts.get(0).getId().equals(contractid)){
					return Result.error("请示编号已经存在,请不要重复添加!");
				}
			}else{
				if(contracts.size() >1 ){
					return Result.error("编号数量异常,请联系管理员!");
				}
			}
		}else{
			//是否需要合同
			if(StringUtil.isNotEmpty(needchack)){
				if(StringUtil.isNotEmpty(apply.getTfaHascontract()) && apply.getTfaHascontract().equals(Constants.Y)) {
					if(contracts.size() == 0){
						return Result.error("请添加合同!");
					}
				}
			}
		}

		return Result.ok(apply);
	}

	public Map<String,Object> getApplyMapStart(HttpServletRequest req) {
		Map<String, Object> map = new HashMap<String, Object>();
		String company = req.getParameter("company");
		List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(company);
		for (Map<String, Object> map2 : maps) {
			map.put((String)map2.get("roleCode"), map2.get("userName"));
		}
		String id = req.getParameter("id");
		TfApply apply = tfApplyService.getById(id);
		String gbmfzr = financeService.getgbmfzr(null);
		if(StringUtil.isNotEmpty(gbmfzr)){
			map.put("gbmfzr", gbmfzr);
		}
		map.put("plan", apply.getTfaPlan());//计划内外
		map.put("headline", apply.getTfaTitle());//标题
		map.put("money",apply.getTfaApplytotal());//金额
		map.put("urgent",apply.getUrgent());//加急
		map.put("projectname",apply.getProjectname());//项目名称
		map.put("company",apply.getCompany());//公司名称
		map.put("hascontract",apply.getTfaHascontract());//是否有合同
		return map;
	}
	public Object getConfirmDetail(HttpServletRequest req,String id) {
		TfApply lf = tfApplyService.getById(id);
		return lf;
	}
	public Result<?> callback(HttpServletRequest req,String id) {
		TfApply lf = tfApplyService.getById(id);
		lf.setFlowstatus(Constants.FLOWABLE_CALLBACK);
		tfApplyService.saveOrUpdate(lf);
		System.out.println("===================leaveflow====callback======================");
		return Result.ok();
	}

	/**
	 * 审批前
	 * @param req
	 * @param data
	 * @param id
	 * @param entity
	 */
	public void getApplyMapAfter(HttpServletRequest req, net.sf.json.JSONObject data, String id, String entity) {
		String flowid = (String) data.get("flowid");
		String status = (String) data.get("status");
		TfApply lf = tfApplyService.getById(id);
		lf.setFlowid(flowid);
		lf.setFlowstatus(status);
		tfApplyService.saveOrUpdate(lf);
	}

	/**
	 *  流程处理
	 *
	 * @return
	 */
	public Result<?> updatestatus(TfApply tfApply) {
		tfApplyService.updateById(tfApply);
		String id = tfApply.getId();
		if(StringUtils.isNotEmpty(id)) {
			tfApply = tfApplyService.getById(id);
			addPurchase(tfApply);
			//出纳
//			financeService.addCashierTodo(tfApply.getTfaApplytotal(), tfApply.getBsncode(), tfApply.getCompany(), tfApply.getTfaTitle(), tfApply.getTfaNum(), tfApply.getId());
			//提醒
			if(tfApply.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
				financeService.tipmsg(tfApply.getId(),tfApply.getTfaNum(),tfApply.getTfaTitle(),tfApply.getCreateBy(),tfApply.getBsncode(),null);
				//推送合同管理员
				String tfaHascontract = tfApply.getTfaHascontract();
				if(StringUtil.isNotEmpty(tfaHascontract)
						&& tfaHascontract.equals(Constants.Y)){//签订合同
					try{
						String type = financeService.getapplytypeCode(tfApply.getTfaApplytype());
						if(type.contains("_")){
							type  = type.split("_")[1];
						}
						Map<String,String> map = financeService.getDictByCode(Constants.ACPUSH);
						if(StringUtil.isNotEmpty(map.get(type))){
							String contractusertype = map.get(type);//合同员类型
							//获取合同类型对应的合同员
							List<String> contractusers = financeService.getacpersion(contractusertype);
							if(contractusers == null ||  contractusers.size() == 0){
								return Result.ok();
							}
							for (String username: contractusers) {
								financeService.tipmsg(tfApply.getId(),tfApply.getTfaNum(),tfApply.getTfaTitle(),username,tfApply.getBsncode(),null);
							}
						}
					}catch (Exception e){
						log.info(Arrays.toString(e.getStackTrace()).replaceAll("\\[|\\]","").replaceAll(",","\n"));
					}
				}
			}
		}
		return Result.ok();
	}

	private void addPurchase(TfApply apply){
		if(StringUtil.isEmpty(apply.getTfaPurchase())){
			return;
		}
		String type = apply.getTfaPurchase();
		if(type.equals(Constants.PURCHASE_NOTHING)){//没有
			return;
		}
		String user  = null;
//		if(type.equals(Constants.PURCHASE_DEP)){//部门自采
//			user = financeService.getPurchaseDep(apply);
//		}
		if(type.equals(Constants.PURCHASE_PURCHASE_DEP)){//采购部自采
			user = financeService.getPurchasePurchaseDep(apply);
		}
		TfBillmsg msg = new TfBillmsg();
		String url = "/finance/tfApply/queryById?id="+apply.getId();//单据信息
		msg.setBsncode(Constants.APPLY);
		msg.setTfbInfotypeid(apply.getId());
		msg.setTfbUrl(url);
		msg.setTfbTitle(apply.getTfaTitle());
		msg.setTfbContxt("您有一项合同需要签订或者物品需要采购");
		msg.setTfbUser(user);
		tfBillmsgService.save(msg);

	}


	/**
	 * 审批完成
	 */
//	public String getApplyMapOver(String id) {
//		TfApply apply = tfApplyService.getById(id);
//		apply.setFlowstatus(Constants.FLOWABLE_PASS);
//		updatestatus(apply);
//		//1.采购推送=>
//		String tfaPurchase = apply.getTfaPurchase();
//		if(tfaPurchase.equals(Constants.PURCHASE_PURCHASE_DEP) && apply.getFlowstatus().equals(Constants.FLOWABLE_PASS)){//采购部自采
////			pushPurchase(apply);
//		}
//		String url = "/finance/tfApply/queryById?id="+id;//单据信息
//		return "success";
//	}


	private String createNum(String companyId ,String bsncode){
		SysDepart depart = sysDepartService.getById(companyId);
		return depart.getShortname() + "-QS-" + DateUtils.getYear() + "-" + StringUtil.getMoreOne(lastNum(companyId));
	}
	private String lastNum(String companyId) {
		Map m = tfApplyService.getMap(getnumwapper(companyId));
		if(m==null) {
			return "0";
		}else {
			return (String)m.get("num");
		}
	}
	private QueryWrapper getnumwapper(String company){
		QueryWrapper<TfApply> wapper = new QueryWrapper<>();
		wapper.eq("company",company);
		wapper.eq("current_year", LocalDate.now().getYear());
		wapper.select("max(RIGHT(tfr_num, 6)) as num");
//		wapper.select("max(tfa_num) as num");
		return wapper;
	}

	/**
	 * 获取请示单/合同单的剩余金额
	 */
	@AutoLog(value = "获取请示单/合同单的剩余金额")
	@ApiOperation(value="获取请示单/合同单的剩余金额", notes="获取请示单/合同单的剩余金额")
	@GetMapping(value = "/getaorcsuramount")
	public Result<?> getaorcsuramount(@RequestParam(name="applynum",required=false) String applynum,
									  @RequestParam(name="contractnum",required=false) String contractnum) {
		BigDecimal  settmoney = getsur(applynum,contractnum);//获取结算
		return Result.ok(settmoney);
	}

	/**
	 * 获取剩余金额
	 * @param applynum
	 * @param contractnum
	 * @return
	 */
	private BigDecimal  getsur(String applynum, String contractnum) {
		//合同编号
		if (StringUtil.isNotEmpty(contractnum) && !contractnum.equals("undefined")) {
			//扣款金额(扣款单)
			BigDecimal deductionDecimal = financeService.getDeductionlist(contractnum);
			/**
			 * 获取结算单金额
			 */
			BigDecimal settsur = financeService.getStatement(contractnum,applynum);
			//已付金额
			BigDecimal alreadyAmount = financeService.getPaidByContractNum(contractnum);
			if (settsur.compareTo(BigDecimal.ZERO) > 0) {
				//结算减去已付减去扣款
				return BigDecimalUtil.safeSubtract(false,settsur,alreadyAmount,deductionDecimal);
			}
			/**
			 * 产值
			 */
			TfContract contract = financeService.getContractByNum(contractnum);
			if(contract == null){
				return BigDecimal.ZERO;
			}
			//获取产值(累计本月审核产值)
			BigDecimal repamount = financeService.getcostobj(contract.getTfcProjectnum());
			if (repamount.compareTo(BigDecimal.ZERO) == 0) {
				//合同单 - 已付金额 - 扣款金额
				return BigDecimalUtil.safeSubtract(false,contract.getTfcAmount(),alreadyAmount,deductionDecimal);
			} else {
				//产值-已付-扣款
				return BigDecimalUtil.safeSubtract(false,repamount,alreadyAmount,deductionDecimal);
			}
		}

		/**
		 * 请示编号
		 */
		if (StringUtil.isNotEmpty(applynum) && !applynum.equals("undefined")) {
			TfApply apply = financeService.getApplyByNum(applynum);
			if(apply == null){
				return BigDecimal.ZERO;
			}
			//已付金额
			BigDecimal alreadyAmount = financeService.getPaidByApplyNum(applynum);
			if (StringUtil.isEmpty(apply.getTfaHascontract()) || !apply.getTfaHascontract().equals(Constants.Y)) {//不签订合同
				//请示金额 - 已付金额
				return BigDecimalUtil.safeSubtract(false,apply.getTfaApplytotal(),alreadyAmount);
			}
			String applytype = apply.getTfaApplytype();
			String code = financeService.getapplytypeCode(applytype);//申请类型编码
			//获取合同
			TfContract contract = financeService.getContractByApplyNum(applynum);
			if(null == contract){//没有查找到合同
				return BigDecimalUtil.safeSubtract(false,apply.getTfaApplytotal(),alreadyAmount);
			}
			/**
			 * 结算金额
			 */
			BigDecimal settsur = financeService.getStatement(contractnum, applynum);
			if (settsur.compareTo(BigDecimal.ZERO) > 0) {
				return BigDecimalUtil.safeSubtract(false,settsur,alreadyAmount);
			}
			/**
			 * 产值
			 */
			BigDecimal repamount = financeService.getcostobj(contract.getTfcProjectnum());
			if (repamount.compareTo(BigDecimal.ZERO) == 0) {
				//请示金额减去已付金额
				return BigDecimalUtil.safeSubtract(false,apply.getTfaApplytotal(),alreadyAmount);
			} else {
				//产值减去已付
				return BigDecimalUtil.safeSubtract(false,repamount,alreadyAmount);//返回产值上报金额
			}
		}
		return BigDecimal.ZERO;
	}


	/**
	 * 获取请示类型,依据公司
	 */
	@AutoLog(value = "依据公司ID获取请示类型")
	@ApiOperation(value="依据公司ID获取请示类型", notes="依据公司ID获取请示类型")
	@GetMapping(value = "/getapplytype")
	public Result<List<TreeSelectModel>> getApplyType(@RequestParam(name="company",required=true) String company) {
		Result<List<TreeSelectModel>> result = new Result<List<TreeSelectModel>>();
		try{
			List<TreeSelectModel> ls = tfApplyService.getApplyType(company, null);
			loadAllCategoryChildren(ls);
			result.setResult(ls);
			result.setSuccess(true);
		}catch (Exception e){
			e.printStackTrace();
			result.setMessage(e.getMessage());
			result.setSuccess(false);
		}
		return result;
	}

	/**
	 * 获取请示类型,依据公司
	 * @return
	 */
	@AutoLog(value = "获取申请类型翻译")
	@ApiOperation(value="获取申请类型翻译", notes="获取申请类型翻译")
	@GetMapping(value = "/translatetype")
	public Result<Object> translatetype() {
		Map<String,String> map = new HashMap<>();
		QueryWrapper<SysCategory> wapper = new QueryWrapper();
		wapper.eq("pid", "0");
		wapper.isNotNull("company");
		List<SysCategory> list = sysCategoryService.list(wapper);
		for (SysCategory c: list) {
			List<TreeSelectModel> temp = this.sysCategoryService.queryListByPid(c.getId());
			if (temp != null && temp.size() > 0) {
				for (TreeSelectModel t: temp){
					String k1 = t.getKey();
					List<TreeSelectModel> temp1 = this.sysCategoryService.queryListByPid(k1);
					for (TreeSelectModel t1: temp1) {
						String k2 = t1.getKey();
						map.put(k1 + "," + k2, t.getTitle() +"/"+ t1.getTitle());
					}
				}
					
			}
		}
		return Result.ok(map);
	}

	/**
	 * 递归求子节点 同步加载用到
	 */
	private void loadAllCategoryChildren(List<TreeSelectModel> ls) {
		for (TreeSelectModel tsm : ls) {
			List<TreeSelectModel> temp = this.sysCategoryService.queryListByPid(tsm.getKey());
			if (temp != null && temp.size() > 0) {
				tsm.setChildren(temp);
				loadAllCategoryChildren(temp);
			}
		}
	}
	/**
	 * 1.小于结算金额
	 * 2.小于产值上报金额
	 * 3.小于剩余金额
	 */



	/**
	 * 导出excel
	 *
	 * @param request
	 */
	@RequestMapping(value = "/exportXls")
	@PermissionData(pageComponent = "finance/TfApplyList")
	public ModelAndView exportXls(HttpServletRequest request, TfApply tfApply) {
		// Step.1 组装查询条件查询数据
		QueryWrapper<TfApply> queryWrapper = QueryGenerator.initQueryWrapper(tfApply, request.getParameterMap());
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		//Step.2 获取导出数据
		List<TfApply> queryList = tfApplyService.list(queryWrapper);
		// 过滤选中数据
		String selections = request.getParameter("selections");
		List<TfApply> tfApplyList = new ArrayList<TfApply>();
		if(oConvertUtils.isEmpty(selections)) {
			tfApplyList = queryList;
		}else {
			List<String> selectionList = Arrays.asList(selections.split(","));
			tfApplyList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		}
		String tfaCodetype = tfApply.getTfaCodetype();
		if(StringUtils.isNotEmpty(tfaCodetype)&&tfaCodetype.equals("apply")) {
			// Step.4 AutoPoi 导出Excel
			ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
			mv.addObject(NormalExcelConstants.FILE_NAME, "请示列表");
			mv.addObject(NormalExcelConstants.CLASS, TfApply.class);
			mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("请示数据", "导出人:"+sysUser.getRealname(), "请示"));
			mv.addObject(NormalExcelConstants.DATA_LIST, tfApplyList);
			return mv;
		}
		
		
		// Step.3 组装pageList
		List<TfApplyTravelPage> pageList = new ArrayList<TfApplyTravelPage>();
		for (TfApply main : tfApplyList) {
			TfApplyTravelPage vo = new TfApplyTravelPage();
			BeanUtils.copyProperties(main, vo);
			List<TfTravelCityfee> tfTravelCityfeeList = tfTravelCityfeeService.selectByMainId(main.getId());
			vo.setTfTravelCityfeeList(tfTravelCityfeeList);
			List<TfTravelOther> tfTravelOtherList = tfTravelOtherService.selectByMainId(main.getId());
			vo.setTfTravelOtherList(tfTravelOtherList);
			List<TfTravelAllowance> tfTravelAllowanceList = tfTravelAllowanceService.selectByMainId(main.getId());
			vo.setTfTravelAllowanceList(tfTravelAllowanceList);
			List<TfTravelStay> tfTravelStayList = tfTravelStayService.selectByMainId(main.getId());
			vo.setTfTravelStayList(tfTravelStayList);
			List<TfTravelTraffic> tfTravelTrafficList = tfTravelTrafficService.selectByMainId(main.getId());
			vo.setTfTravelTrafficList(tfTravelTrafficList);
			List<TfTravelTrip> tfTravelTripList = tfTravelTripService.selectByMainId(main.getId());
			vo.setTfTravelTripList(tfTravelTripList);
			pageList.add(vo);
		}

		// Step.4 AutoPoi 导出Excel
		ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		mv.addObject(NormalExcelConstants.FILE_NAME, "请示列表");
		mv.addObject(NormalExcelConstants.CLASS, TfApplyTravelPage.class);
		mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("请示数据", "导出人:"+sysUser.getRealname(), "请示"));
		mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
		return mv;
	}

	/**
	 * 通过excel导入数据
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value = "/importExcel", method = RequestMethod.POST)
	public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			MultipartFile file = entity.getValue();// 获取上传文件对象
			ImportParams params = new ImportParams();
			params.setTitleRows(2);
			params.setHeadRows(1);
			params.setNeedSave(true);
			try {
				List<TfApplyPage> list = ExcelImportUtil.importExcel(file.getInputStream(), TfApplyPage.class, params);
				for (TfApplyPage page : list) {
					TfApply po = new TfApply();
					BeanUtils.copyProperties(page, po);
					tfApplyService.saveMain(po, page.getTfTravelCityfeeList(),page.getTfTravelOtherList(),page.getTfTravelAllowanceList(),page.getTfTravelStayList(),page.getTfTravelTrafficList(),page.getTfTravelTripList());
				}
				return Result.ok("文件导入成功！数据行数:" + list.size());
			} catch (Exception e) {
				log.error(e.getMessage(),e);
				return Result.error("文件导入失败:"+e.getMessage());
			} finally {
				try {
					file.getInputStream().close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return Result.ok("文件导入失败！");
	}




}
