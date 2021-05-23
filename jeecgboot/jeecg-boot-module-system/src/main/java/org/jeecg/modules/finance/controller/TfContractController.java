package org.jeecg.modules.finance.controller;

import java.io.UnsupportedEncodingException;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.service.*;
import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.StringUtil;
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
import org.jeecg.modules.finance.vo.TfContractPage;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;

 /**
 * @Description: 合同单
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Api(tags="合同单")
@RestController
@RequestMapping("/finance/tfContract")
@Slf4j
public class TfContractController {
	@Autowired
	private ITfContractService tfContractService;
	@Autowired
	private ITfCostobjectService tfCostobjectService;
	 @Autowired
	 private ITfStandingBookService tfStandingBookService;
	 @Autowired
	 private IFinanceService financeService;
	 @Autowired
	 private ITfContractManagementService tfContractManagementService;
	 @Autowired
	 private ITfApplyService tfApplyService;
	 @Autowired
	 private IFlowPositionUserService flowPositionUserService;
	 @Autowired
	 private ITfFinanceCostobjectService tfFinanceCostobjectService;

	 /**
	 * 分页列表查询
	 *
	 * @param tfContract
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "合同单-分页列表查询")
	@ApiOperation(value="合同单-分页列表查询", notes="合同单-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfContractList")
	public Result<?> queryPageList(TfContract tfContract,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfContract> queryWrapper = QueryGenerator.initQueryWrapper(tfContract, req.getParameterMap());
		Page<TfContract> page = new Page<TfContract>(pageNo, pageSize);
		queryWrapper.orderByDesc("tfc_company","tfc_projectclassify","create_time");
		IPage<TfContract> pageList = tfContractService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 * @param tfContractPage
	 * @return
	 */
	@AutoLog(value = "合同单-添加")
	@ApiOperation(value="合同单-添加", notes="合同单-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfContractPage tfContractPage) {
		tfContractPage.setCurrentYear(LocalDate.now().getYear()+"");
		//处理子表单
		List<TfCostobject> list = tfContractPage.getTfCostobjectList();
		for (TfCostobject cost: list) {
			cost.setId(UUID.randomUUID().toString().replaceAll("-",""));
		}
		boolean fg = hasContractByNum(tfContractPage.getTfcProjectnum());
		if(fg){
			Result.ok("失败,合同编号已经存在！");
		}
		TfContract tfContract = new TfContract();
		BeanUtils.copyProperties(tfContractPage, tfContract);
		tfContract.setFlowkey(financeService.getFlowKeyByApplyNum(tfContract.getTfcApplynum(), tfContract.getBsncode()));
		tfContract.setTfcInclude("1");
		tfContractService.saveMain(tfContract, tfContractPage.getTfCostobjectList());
		if(Constants.IS_TEST){test(tfContract);}
		return Result.ok("添加成功！");
	}

	 /**
	  * 是否有已审批的合同
	  * @param contractnum
	  * @return
	  */
	 private boolean hasContractByNum(String contractnum) {
		 QueryWrapper<TfContract> wrapper = new QueryWrapper<TfContract>();
		 wrapper.eq("tfc_projectnum",contractnum);
		 wrapper.eq("flowstatus",Constants.FLOWABLE_PASS);
		 int count = tfContractService.count(wrapper);
		 if(count > 0){
		 	return true;
		 }
		 return false;
	 }

	 private void test(TfContract con) {
		con.setFlowstatus(Constants.FLOWABLE_PASS);
		tfContractService.updateById(con);
		updatestatus(con);
	 }

	 @AutoLog(value = "同步合同台账数据")
	 @ApiOperation(value="同步合同台账数据", notes="同步合同台账数据")
	 @GetMapping(value = "/SynchronizeData")
	 public Result<?> SynchronizeData(@RequestParam(name="contractnum",required=true) String contractnum) {
		TfContract contract = financeService.getContractByNum(contractnum);
		if(contract == null){
			return Result.error("添加成功！");
		}
		addContract(contract);
		return Result.ok("添加成功！");
	 }

	 /**queryByNum
	  *  流程处理
	  *
	  * @return
	  */
	 public Result<?> updatestatus(TfContract tfContract) {
		 tfContractService.updateById(tfContract);
		 tfContract = tfContractService.getById(tfContract.getId());
		 addContract(tfContract);
		 //出纳
//		 financeService.addCashierTodo(tfContract.getTfcAmount(), tfContract.getBsncode(), tfContract.getTfcCompany(), tfContract.getTfcContractname(), tfContract.getTfcProjectnum(),tfContract.getId());
		 //提醒
		 if(tfContract.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
			 financeService.tipmsg(tfContract.getId(),tfContract.getTfcProjectnum(),tfContract.getTfcContractname(),tfContract.getCreateBy(),tfContract.getBsncode(),null);
		 }
		 return Result.ok("编辑成功!");
	 }

	 @AutoLog(value = "获取合同成本对象")
	 @ApiOperation(value="获取合同成本对象", notes="获取合同成本对象")
	 @GetMapping(value = "/getCostObjectByContractNum")
	 public Result<?> getCostObjectByContractNum(@RequestParam(name="contractnum",required=true) String contractnum){
		TfContract contract = financeService.getContractByNum(contractnum);
		if(contract == null){
			return Result.error("编号不存在,未找到合同审批单!");
		}
		List<Map<String, Object>> list = financeService.getContractCost(contract.getId());
		return 	Result.ok(list);
	 }



	 @AutoLog(value = "获取合同单的成本对象,合同编号和公司,优先查询合同编号的,没有选择公司的")
	 @ApiOperation(value="获取合同单的成本对象,合同编号和公司,优先查询合同编号的,没有选择公司的", notes="获取合同单的成本对象,合同编号和公司,优先查询合同编号的,没有选择公司的")
	 @GetMapping(value = "/getContractCost")
	 public Result<?> getContractCost(@RequestParam(name="contractnum",required=false) String contractnum,
	                                  @RequestParam(name="company",required=false) String company){
	 	TfContract contract = financeService.getContractByNum(contractnum);
		 List<Map<String, Object>> list = new ArrayList<>();
		 if(contract == null && StringUtil.isNotEmpty(company)){
		 	queryCompanyCostObj(list, company);
			return Result.ok(list);
		}
		if(StringUtils.isNotEmpty(contractnum)){
			list = financeService.getContractCost(contract.getId());
			if(list.size() == 0){
				queryCompanyCostObj(list, contract.getTfcCompany());
			}else{
				for (Map<String,Object> map : list) {
					map.put("title",map.get("text"));
				}
			}
			return Result.ok(list);
		}
		 return Result.error("编号不存在");
	 }

	 /**
	  * 某公司的成本对象
	  * @param list
	  * @param company
	  */
	 private void queryCompanyCostObj(List<Map<String, Object>> list, String company) {
		 QueryWrapper<TfFinanceCostobject> queryWrapper = new QueryWrapper<>();
		 queryWrapper.eq("tffc_company", company);
		 List<TfFinanceCostobject> costlist = tfFinanceCostobjectService.list(queryWrapper);
		 for (TfFinanceCostobject cost: costlist) {
			 Map<String,Object> map = new HashMap<>();
			 map.put("value", cost.getId());
			 map.put("text", cost.getTffcConstname());
			 map.put("title", cost.getTffcConstname());
			 list.add(map);
		 }
	 }

	 @AutoLog(value = "获取合同单的成本对象的初始金额")
	 @ApiOperation(value="获取合同单的成本对象的初始金额", notes="获取合同单的成本对象的初始金额")
	 @GetMapping(value = "/getCostAmount")
	 public Result<?> getCostAmount(@RequestParam(name="contractnum",required=true) String contractnum,
									@RequestParam(name="costobj",required=true) String costobj) {
		 TfContract contract = financeService.getContractByNum(contractnum);
		 if(contract == null || !contract.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
			 return Result.ok();
		 }
	 	List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(contract.getId());
		BigDecimal decimal = BigDecimal.ZERO;
		for (TfCostobject cost: tfCostobjectList) {
	 		if(cost.getTfcoName().equals(costobj)){
	 			decimal = cost.getTfcoAmount();
	 			break;
			}
	 	}
		return Result.ok(decimal);
	 }


	/**
	 *  编辑
	 *
	 * @param tfContractPage
	 * @return
	 */
	@AutoLog(value = "合同单-编辑")
	@ApiOperation(value="合同单-编辑", notes="合同单-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfContractPage tfContractPage) {
		TfContract tfContract = new TfContract();
		BeanUtils.copyProperties(tfContractPage, tfContract);
		TfContract tfContractEntity = tfContractService.getById(tfContract.getId());
		if(tfContractEntity==null) {
			return Result.error("未找到对应数据");
		}
		tfContract.setFlowkey(financeService.getFlowKeyByApplyNum(tfContract.getTfcApplynum(), tfContract.getBsncode()));
		tfContract.setTfcInclude("1");
		tfContractService.updateMain(tfContract, tfContractPage.getTfCostobjectList());
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同单-通过id删除")
	@ApiOperation(value="合同单-通过id删除", notes="合同单-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfContractService.delMain(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "合同单-批量删除")
	@ApiOperation(value="合同单-批量删除", notes="合同单-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfContractService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功！");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同单-通过id查询")
	@ApiOperation(value="合同单-通过id查询", notes="合同单-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfContract tfContract = tfContractService.getById(id);
		if(tfContract==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfContract);

	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "成本对象通过主表ID查询")
	@ApiOperation(value="成本对象主表ID查询", notes="成本对象-通主表ID查询")
	@GetMapping(value = "/queryTfCostobjectByMainId")
	public Result<?> queryTfCostobjectListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(id);
		return Result.ok(tfCostobjectList);
	}

     /**
      * 依据合同编号获取请示信息
      */
     @AutoLog(value = "通过合同编号查询信息")
     @ApiOperation(value="通过合同编号查询信息", notes="通过合同编号查询信息")
     @GetMapping(value = "/queryByNum")
     public Result<?> queryByNum(@RequestParam(name="num",required=true) String num) {
         QueryWrapper<TfContract> wrapper = new QueryWrapper<TfContract>();
         wrapper.eq("tfc_projectnum",num);
         wrapper.eq("flowstatus",Constants.FLOWABLE_PASS);
         tfContractService.getOne(wrapper);
         TfContract tfContract = tfContractService.getOne(wrapper);
         if(tfContract==null) {
             return Result.error("未找到对应数据");
         }
         return Result.ok(tfContract);
     }
	 /**
	  * 依据请示编号获取请示信息
	  */
	 @AutoLog(value = "通过请示编号查询信息")
	 @ApiOperation(value="通过请示编号查询信息", notes="通过请示编号查询信息")
	 @GetMapping(value = "/queryByApplyNum")
	 public Result<?> queryByApplyNum(@RequestParam(name="num",required=true) String num) {
		 QueryWrapper<TfContract> wrapper = new QueryWrapper<TfContract>();
		 wrapper.eq("tfc_applynum",num);
		 tfContractService.getOne(wrapper);
		 TfContract tfContract = tfContractService.getOne(wrapper);
		 if(tfContract==null) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.ok(tfContract);
	 }


	 /**
	  * 审批完成后入合同台账
	  */
	 private void addContract(TfContract TfContract){
		 try {
			 QueryWrapper<TfStandingBook>  queryWrapper = new QueryWrapper<>();
			 queryWrapper.eq("tfsb_cnum",TfContract.getTfcProjectnum());
			 TfStandingBook book = tfStandingBookService.getOne(queryWrapper);
			 if(book == null){
				 book = new TfStandingBook();
				 book.setTfsbCnum(TfContract.getTfcProjectnum());
				 book.setCurrentYear(LocalDate.now().getYear()+"");
			 }
			 book.setTfsbCnum(TfContract.getTfcProjectnum());
			 book.setTfsbCompany(TfContract.getTfcCompany());
			 book.setTfsbPname(TfContract.getTfcProjectname());
			 book.setTfsbCname(TfContract.getTfcContractname());
			 book.setTfsbPb(TfContract.getTfcCompanyb());
			 book.setTfsbContext(TfContract.getTfcContext());
			 book.setTfsbCtype(TfContract.getTfcProjectclassify());
			 book.setTfsbPayterm(TfContract.getTfcPaymentterms());
			 book.setTfsbCamount(TfContract.getTfcAmount());
			 book.setTfsbPtax(TfContract.getTfcUcontractprice());
			 book.setTfsbIntax(TfContract.getTfcAmounttax());
			 //查询合同管理
			 QueryWrapper<TfContractManagement> wrapper = new QueryWrapper<TfContractManagement>();
			 wrapper.eq("tfcm_num",TfContract.getTfcProjectnum());
			 TfContractManagement entity = tfContractManagementService.getOne(wrapper);
			 book.setTfsbSigningtime(entity.getTfcmDate());
			 book.setTfsbWarrant(entity.getTfcmDeposit());
			 book.setTfsbWarranttime(entity.getTfcmPaytime());
			 book.setTfsbCertificatenum(entity.getTfcmLandnum());
			 book.setTfsbConstruction(entity.getTfcmCertificate());
			 book.setTfsbStamptax(entity.getTfcmTax());
			 book.setTfsbStampamount(entity.getTfcmPtax());
			 tfStandingBookService.updateById(book);
		 }catch (Exception e){
			 log.info("\n--------->异常:"
					 + Arrays.toString(e.getStackTrace()).replaceAll("\\[|\\]", "").replaceAll(",", "\n--->"));
		 }
	 }

	 public Map<String,Object> getApplyMapStart(HttpServletRequest req) {
		 Map<String, Object> map = new HashMap<String, Object>();
		 String company = req.getParameter("company");
		 List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(company);
		 for (Map<String, Object> map2 : maps) {
			 map.put((String)map2.get("roleCode"), map2.get("userName"));
		 }
		 String id = req.getParameter("id");

		 TfContract contract = tfContractService.getById(id);
		 map.put("gbmfzr", financeService.getgbmfzr(null));
		 map.put("headline", contract.getTfcContractname());
		 if (StringUtil.isNotEmpty(contract.getTfcAmount())) {
			 map.put("money",contract.getTfcAmount());
		 }else{
			 map.put("money",0);
		 }
		 map.put("urgent",contract.getUrgent());//加急
		 map.put("projectname",contract.getTfcProjectname());//项目名称
		 map.put("company",contract.getTfcCompany());//公司名称
		 return map;
	 }
	 public Object getConfirmDetail(HttpServletRequest req,String id) {
		 TfContract lf = tfContractService.getById(id);
		 return lf;
	 }
	 public Result<?> callback(HttpServletRequest req,String id) {
		 TfContract lf = tfContractService.getById(id);
		 lf.setFlowstatus(Constants.FLOWABLE_CALLBACK);
		 tfContractService.saveOrUpdate(lf);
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
		 TfContract lf = tfContractService.getById(id);
		 lf.setFlowid(flowid);
		 lf.setFlowstatus(status);
		 tfContractService.saveOrUpdate(lf);
	 }

    /**
    * 导出excel
    *
    * @param request
    * @param tfContract
    */
    @RequestMapping(value = "/exportXls")
    @PermissionData(pageComponent = "finance/TfContractList")
    public ModelAndView exportXls(HttpServletRequest request, TfContract tfContract) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<TfContract> queryWrapper = QueryGenerator.initQueryWrapper(tfContract, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<TfContract> queryList = tfContractService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<TfContract> tfContractList = new ArrayList<TfContract>();
      if(oConvertUtils.isEmpty(selections)) {
          tfContractList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          tfContractList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<TfContractPage> pageList = new ArrayList<TfContractPage>();
      for (TfContract main : tfContractList) {
          TfContractPage vo = new TfContractPage();
          BeanUtils.copyProperties(main, vo);
          List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(main.getId());
          vo.setTfCostobjectList(tfCostobjectList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "合同单列表");
      mv.addObject(NormalExcelConstants.CLASS, TfContractPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("合同单数据", "导出人:"+sysUser.getRealname(), "合同单"));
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
              List<TfContractPage> list = ExcelImportUtil.importExcel(file.getInputStream(), TfContractPage.class, params);
              for (TfContractPage page : list) {
                  TfContract po = new TfContract();
                  BeanUtils.copyProperties(page, po);
                  tfContractService.saveMain(po, page.getTfCostobjectList());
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
