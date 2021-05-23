package org.jeecg.modules.finance.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.ReflectHelper;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.service.*;
import org.jeecg.modules.finance.vo.TfContractManagementPage;
import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.StringUtil;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecgframework.poi.util.PoiPublicUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 合同管理
 * @Author: jeecg-boot
 * @Date:   2020-06-10
 * @Version: V1.0
 */
@Api(tags="合同管理")
@RestController
@RequestMapping("/finance/tfContractManagement")
@Slf4j
public class TfContractManagementController extends JeecgController<TfContractManagement, ITfContractManagementService> {
	@Autowired
	private ITfContractManagementService tfContractManagementService;
	 @Autowired
	 private ITfStandingBookService tfStandingBookService;
	 @Autowired
	 private ITfContractService tfContractService;
	 @Autowired
	 private IFinanceService financeService;
	 @Autowired
	 private ITfCostobjectService tfCostobjectService;

	/**
	 * 分页列表查询
	 *
	 * @param tfContractManagement
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "合同管理-分页列表查询")
	@ApiOperation(value="合同管理-分页列表查询", notes="合同管理-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfContractManagementList")
	public Result<?> queryPageList(TfContractManagement tfContractManagement,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfContractManagement> queryWrapper = QueryGenerator.initQueryWrapper(tfContractManagement, req.getParameterMap());
		Page<TfContractManagement> page = new Page<TfContractManagement>(pageNo, pageSize);
		queryWrapper.orderByDesc("company","tfcm_type","create_time");
		IPage<TfContractManagement> pageList = tfContractManagementService.page(page, queryWrapper);
		return Result.ok(pageList);
	}

	/**
	 *   添加
	 *
	 * @param tfContractManagementPage
	 * @return
	 */
	@AutoLog(value = "合同管理-添加")
	@ApiOperation(value="合同管理-添加", notes="合同管理-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfContractManagementPage tfContractManagementPage) {
		tfContractManagementPage.setTfcmApplynum(tfContractManagementPage.getTfcmApplynum().trim());
		tfContractManagementPage.setCurrentYear(LocalDate.now().getYear()+"");
		TfContractManagement tfContractManagement = new TfContractManagement();
		BeanUtils.copyProperties(tfContractManagementPage, tfContractManagement);
		if(StringUtil.isEmpty(tfContractManagement.getTfcSupplement())){
			String num = createNum(tfContractManagement);
			tfContractManagement.setTfcmNum(num);
			tfContractManagementPage.setTfcmNum(num);
		}else{
			TfContract supplContract = financeService.getContractByNum(tfContractManagement.getTfcSupplementnum());
			if(supplContract == null){
				return Result.error("失败,未找到合同编号:" + tfContractManagementPage.getTfcSupplementnum()+"请核对!");
			}
			QueryWrapper<TfContractManagement> wapper = getnumwapper(tfContractManagement);
			wapper.eq("current_year", supplContract.getCurrentYear());
			wapper.like("tfcm_num",tfContractManagement.getTfcSupplementnum());
			List<TfContractManagement> list = tfContractManagementService.list(wapper);
			String contractnum = getSupplementNum(list,tfContractManagement.getTfcSupplementnum());
//			int count = tfContractManagementService.count(wapper);
//			String contractnum = tfContractManagement.getTfcSupplementnum() + "补0" + count;
			tfContractManagement.setTfcmNum(contractnum);
			tfContractManagementPage.setTfcmNum(contractnum);
		}
		TfContractManagement manage = tfContractManagementService.getById(tfContractManagement.getId());
		String num = null;
		if(manage != null){
			num = manage.getTfcmNum();
		}
		//生成合同台账编号
		addContractBook(tfContractManagement,num);
		tfContractManagement.setTfcApplycode(getApplyCode(tfContractManagement));
		tfContractManagementService.saveMain(tfContractManagement, tfContractManagementPage.getTfCostobjectList());
		return Result.ok("添加成功！");
	}

	/**
	 * 获取补充编号
	 */
	private String getSupplementNum(List<TfContractManagement> list,String contractnum) {
		if(list.size() == 1){
			return list.get(0).getTfcmNum() + "补01";
		}
		int i = 1;
		for (TfContractManagement entity: list) {
			String num = entity.getTfcmNum();
			if(num.contains("补")){
				i++;
			}
		}
		return contractnum + "补0" +  i;
	}

	/*
	合同编号规则
		公司
		合同类型
		年份
		数量累计
	 */
	private String createNum(TfContractManagement management){
		QueryWrapper<TfContractManagement> wapper = getnumwapper(management);
		wapper.eq("current_year", LocalDate.now().getYear());
		wapper.last("and CHAR_LENGTH(tfcm_num)=LENGTH(tfcm_num)");
		wapper.select("max(tfcm_num) as num");
		Map<String, Object>  map = tfContractManagementService.getMap(wapper);
		String code = financeService.getprojectCode(management.getProjectname()) + "-" +
				management.getTfcmType() + "-" + LocalDate.now().getYear() +"-";
		if(map==null) {
			return code + String.format("%0"+4+"d", 1);
		}else {
			return code + StringUtil.getMoreOne(map.get("num").toString(),4);
		}
	}

	public static void main(String[] args) {
		System.out.println(StringUtil.getMoreOne("ASHP-JA-2020-0001",4));
	}

//	private String backRealNum(List<TfContractManagement> list, int index){
//		TfContractManagement manage = list.get(index);
//		String [] arr = manage.getTfcmNum().split("-");
//		String backnum = null;
//		try{
//			String num = arr[arr.length-1];
//			backnum = Integer.parseInt(num) + "";
//		}catch (Exception e){
//			if(list.size() == 1){//治疗一出手就是非法编号
//				return "0";
//			}
//			index++;
//			return backRealNum(list,index);
//		}
//		return backnum;
//	}
	 private QueryWrapper getnumwapper(TfContractManagement contarctmanager){
		 QueryWrapper<TfContractManagement> wapper = new QueryWrapper<>();
		 wapper.eq("company",contarctmanager.getCompany());
		 wapper.eq("tfcm_type",contarctmanager.getTfcmType());
		 return wapper;
	 }
	 /**
	  * 生成合同台账编号
	  * @param tfContractManagement
	  * @param num
	  */
	 private void addContractBook(TfContractManagement tfContractManagement, String num) {
	 	TfContract contract = financeService.getContractByNum(num);
	 	if(null != contract){//同步数据
			addContract(contract);
			return;
	 	}

		 QueryWrapper<TfStandingBook>  queryWrapper = new QueryWrapper<>();
		 queryWrapper.eq("tfsb_cnum",num);
		 TfStandingBook book = tfStandingBookService.getOne(queryWrapper);
		 if(book == null){
			 book = new TfStandingBook();
		 }
		 book.setTfsbCnum(tfContractManagement.getTfcmNum());
		 book.setCurrentYear(LocalDate.now().getYear()+"");
		 tfStandingBookService.save(book);
	 }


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

//	 公司+项目+JA+年份+编号
	 /**
	  * 审批完成后入合同台账
	  */
//	 private void addContract(TfContractManagement entity){
//		 try {
//			 QueryWrapper<TfStandingBook>  queryWrapper = new QueryWrapper<>();
//			 queryWrapper.eq("tfsb_cnum",entity.getTfcmNum());
//			 TfStandingBook book = tfStandingBookService.getOne(queryWrapper);
//			 //查询合同管理
//			 book.setTfsbSigningtime(entity.getTfcmDate());
//			 book.setTfsbWarrant(entity.getTfcmDeposit());
//			 book.setTfsbWarranttime(entity.getTfcmPaytime());
//			 book.setTfsbCertificatenum(entity.getTfcmLandnum());
//			 book.setTfsbConstruction(entity.getTfcmCertificate());
//			 book.setTfsbStamptax(entity.getTfcmTax());
//			 book.setTfsbStampamount(entity.getTfcmPtax());
//			 tfStandingBookService.updateById(book);
//		 }catch (Exception e){
//			 log.info("\n--------->异常:"
//					 + Arrays.toString(e.getStackTrace()).replaceAll("\\[|\\]", "").replaceAll(",", "\n--->"));
//		 }
//	 }

	 /**
	  *  流程处理
	  *
	  * @return
	  */
	 public Result<?> updatestatus(TfContractManagement tfContractManagement) {
		 tfContractManagementService.updateById(tfContractManagement);
		 return Result.ok("成功!");
	 }

	 /**
      *  编辑
      *
      * @param tfContractManagementPage
      * @return
      */
	@AutoLog(value = "合同管理-编辑")
	@ApiOperation(value="合同管理-编辑", notes="合同管理-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfContractManagementPage tfContractManagementPage) {
		String applynum = tfContractManagementPage.getTfcmApplynum();
		if(StringUtil.isNotEmpty(applynum)){
			tfContractManagementPage.setTfcmApplynum(applynum.trim());
		}
		TfContractManagement tfContractManagement = new TfContractManagement();
		BeanUtils.copyProperties(tfContractManagementPage, tfContractManagement);
		tfContractManagement.setTfcApplycode(getApplyCode(tfContractManagement));
		tfContractManagementService.updateMain(tfContractManagement, tfContractManagementPage.getTfCostobjectList());
//		tfContractManagementService.updateById(tfContractManagement);
		TfContractManagement manage = tfContractManagementService.getById(tfContractManagement.getId());
		//生成合同台账编号
		addContractBook(tfContractManagement, manage.getTfcmNum());
		return Result.ok("编辑成功!");
	}

	private String getApplyCode(TfContractManagement tfContractManagement){
		String code = "";
		try {
			TfApply apply = financeService.getApplyByNum(tfContractManagement.getTfcmApplynum());
			code = financeService.getApplyOneType(apply.getTfaApplytype());
		}catch (Exception e){

		}
		return code;
	}


	@AutoLog(value = "添加请示编码")
	@ApiOperation(value="添加请示编码", notes="添加请示编码")
	@GetMapping(value = "/savecode")
	public Result<?> savecode(@RequestParam(name="tfcApplycode",required=true) String applycode,
							  @RequestParam(name="id",required=true) String id) {
		TfContractManagement contractmanage = tfContractManagementService.getById(id);
		contractmanage.setTfcApplycode(financeService.getApplyOneType(applycode));
		tfContractManagementService.updateById(contractmanage);
		return Result.ok();
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同管理-通过id删除")
	@ApiOperation(value="合同管理-通过id删除", notes="合同管理-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfContractManagementService.delMain(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "合同管理-批量删除")
	@ApiOperation(value="合同管理-批量删除", notes="合同管理-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfContractManagementService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同管理-通过id查询")
	@ApiOperation(value="合同管理-通过id查询", notes="合同管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfContractManagement tfContractManagement = tfContractManagementService.getById(id);
		if(tfContractManagement==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfContractManagement);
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
	  * 获取合同管理信息
	  */
	 @AutoLog(value = "合同管理-通过合同编号查询信息")
	 @ApiOperation(value="合同管理-通过合同编号查询信息", notes="合同管理-通过合同编号查询信息")
	 @GetMapping(value = "/queryByNumManage")
	 public Result<?> queryByNumManage(@RequestParam(name="num",required=true) String num) {
		 QueryWrapper<TfContractManagement> wrapper = new QueryWrapper<TfContractManagement>();
		 wrapper.eq("tfcm_num",num);
		 TfContractManagement entity = tfContractManagementService.getOne(wrapper);
		 if(entity==null) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.ok(entity);
	 }

	 /**
	  * 依据合同编号获取请示信息
	  */
	 @AutoLog(value = "合同管理-通过合同编号查询信息")
	 @ApiOperation(value="合同管理-通过合同编号查询信息", notes="合同管理-通过合同编号查询信息")
	 @GetMapping(value = "/queryByNum")
	 public Result<?> queryByNum(@RequestParam(name="num",required=true) String num ,
								 @RequestParam(name="hasContract",required=false) String hasContract) {
		 QueryWrapper<TfContractManagement> wrapper = new QueryWrapper<TfContractManagement>();
		 wrapper.eq("tfcm_num",num);
		 TfContractManagement entity = tfContractManagementService.getOne(wrapper);
		 if(entity==null) {
			 return Result.error("未找到对应数据");
		 }
		 if(StringUtil.isNotEmpty(hasContract)){//合同编号唯一校验
			 QueryWrapper<TfContract> contractQueryWrapper = new QueryWrapper<TfContract>();
			 contractQueryWrapper.eq("tfc_projectnum",num);
			 contractQueryWrapper.and(e->e.eq("flowstatus",Constants.FLOWABLE_RUNNING)
			 .or().eq("flowstatus",Constants.FLOWABLE_DRAFT)
			 .or().eq("flowstatus",Constants.FLOWABLE_PASS));
			 int count = tfContractService.count(contractQueryWrapper);
			 if(count != 0){
				 return Result.error("合同编号已经存在,请不要重复添加!");
			 }
		 }
		 return Result.ok(entity);
	 }



	 /**
	  * 导出excel
	  *
	  * @param request
	  * @param tfContractManagement
	  */
	 @RequestMapping(value = "/exportXls")
	 public ModelAndView exportXls(HttpServletRequest request, TfContractManagement tfContractManagement) {
		 // Step.1 组装查询条件查询数据
		 QueryWrapper<TfContractManagement> queryWrapper = QueryGenerator.initQueryWrapper(tfContractManagement, request.getParameterMap());
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 //Step.2 获取导出数据
		 List<TfContractManagement> queryList = tfContractManagementService.list(queryWrapper);
		 // 过滤选中数据
		 String selections = request.getParameter("selections");
		 List<TfContractManagement> tfContractManagementList = new ArrayList<TfContractManagement>();
		 if(oConvertUtils.isEmpty(selections)) {
			 tfContractManagementList = queryList;
		 }else {
			 List<String> selectionList = Arrays.asList(selections.split(","));
			 tfContractManagementList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		 }

		 // Step.3 组装pageList
		 List<TfContractManagementPage> pageList = new ArrayList<TfContractManagementPage>();
		 for (TfContractManagement main : tfContractManagementList) {
			 TfContractManagementPage vo = new TfContractManagementPage();
			 BeanUtils.copyProperties(main, vo);
			 List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(main.getId());
			 vo.setTfCostobjectList(tfCostobjectList);
			 pageList.add(vo);
		 }

		 // Step.4 AutoPoi 导出Excel
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "tf_contract_management列表");
		 mv.addObject(NormalExcelConstants.CLASS, TfContractManagementPage.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("tf_contract_management数据", "导出人:"+sysUser.getRealname(), "tf_contract_management"));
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
				List<TfContractManagementPage> list = ExcelImportUtil.importExcel(file.getInputStream(), TfContractManagementPage.class, params);
				for (TfContractManagementPage page : list) {
					TfContractManagement po = new TfContractManagement();
					BeanUtils.copyProperties(page, po);
					tfContractManagementService.saveMain(po, page.getTfCostobjectList());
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





	 /**
	  *
	  * 合同导入
	  * @param request
	  * @return
	  */
	 @RequestMapping(value = "/importContractExcel", method = RequestMethod.POST)
	 public Result<?> importContractExcel(HttpServletRequest request) throws IOException, ServletException {
    	List<TfContractManagement> managementList = new ArrayList<>();
		 Part part = null;
		 Collection<Part> parts = request.getParts();
		 for (Part p: parts) {
			 part = p;
		 }
		 usermap = financeService.getUserMap();
		 companymap = financeService.companyMap();
		 projectmap = financeService.projectmap();
		 invoicecode = reversal(financeService.getDictByCode("Invoicetype"));//发票
		 contracttype = reversal(financeService.getDictByCode("contracttype"));//合同分类
		 partbmap = financeService.getpartBmap();//合作单位
		 List<TfContractManagement> managecontractlist = new ArrayList<>();
		 List<TfContract> contractlist = new ArrayList<>();
		 List<TfStandingBook> booklist = new ArrayList<>();
		 String filename = part.getName();
		 Workbook book = new XSSFWorkbook(part.getInputStream());
		 int num = book.getNumberOfSheets();
		 for (int x = 0; x < num; x++) {

		 Sheet sheet = book.getSheetAt(x);
		 int rowsize = sheet.getLastRowNum();
		 Map<Integer,String> titlemap = new HashMap<>();
		 List<Map<String,Object>> datalist = new ArrayList<>();
		 for (int i = 0; i < rowsize; i++) {
			Row row = sheet.getRow(i);
			Map<String,Object> data = new HashMap<>();
			 for (int j = 0; j < row.getLastCellNum(); j++) {
				 Cell cell = row.getCell(j);
				 if(i != 0 && j == 22 && StringUtil.isNotEmpty(cell)){
					 String str = titlemap.get(j);
					 try{
						 data.put(str,cell.getDateCellValue());
					 }catch (Exception e){

					 }
					 continue;
				 }
				 String cellval = getKeyValue(cell);
				 if(i ==0){
					 if(cellval == null){
						 continue;
					 }
					 cellval = cellval.trim();
					 if(cellval.equals("已付款")){
						 cellval = "已付金额";
					 }
					 if(cellval.equals("未付款")){
						 cellval = "未付金额";
					 }
					 if(cellval.equals("合同签字人")){
					 	cellval = "创建人";
					 }
					 if(cellval.equals("合同签订时间")){
						 cellval = "签订时间";
					 }
					 titlemap.put(j,cellval);
					 continue;
				 }
				 String str = titlemap.get(j);
				 if(!StringUtil.isNotEmpty(str)){
				 	continue;
				 }
				 if(!StringUtil.isNotEmpty(cellval)){
					 cellval = "";
				 }
				 str = titlemap.get(j).replaceAll("；",";");
				 cellval = cellval.replaceAll("；","");
//				 cellval = cellval.replaceAll("%","&");
//				 if(str.equals("合同签字人")){
//					str = "创建人";
//					cellval =
//				 }
				 Object dataval = cellval;
				 if(StringUtil.isNotEmpty(cellval)){

					 if(str.contains("金额") || str.equals("合同不含税价") || str.equals("进项税额") || str.equals("发票不含税价") || str.equals("发票进项税") || str.equals("印花税额")){
//						try{
							dataval = new BigDecimal(cellval);
//						}catch (Exception e){
							System.out.println(str+"============>"+dataval);
//						}
					 }
					 if(str.equals("签订时间")){
						 try {
							 dataval = DateUtils.parseStringToDate(str);
						 } catch (ParseException e) {
							 e.printStackTrace();
						 }
					 }
				 }
				 data.put(str,dataval);
			 }
			 if(data.isEmpty()) {
				 continue;
			 }
			 //生成管理合同数据
			 TfContractManagement manager = new TfContractManagement();
			 getMap(TfContractManagement.class,manager,data);
			 if(StringUtil.isEmpty(manager.getTfcmNum())){
			 	continue;
			 }
			 manager.setCurrentYear(getNumYear(manager.getTfcmNum()));
			 managecontractlist.add(manager);

			 //生成合同数据
			 TfContract contract = new TfContract();
			 getMap(TfContract.class,contract,data);
			 contract.setCurrentYear(getNumYear(contract.getTfcProjectnum()));
			 contract.setFlowstatus(Constants.FLOWABLE_PASS);
			 contractlist.add(contract);

			 //生成合同台账数据
			 TfStandingBook contractbook = new TfStandingBook();
			 getMap(TfStandingBook.class,contractbook,data);
			 contractbook.setCurrentYear(getNumYear(contractbook.getTfsbCnum()));
			 booklist.add(contractbook);
			 if(data.isEmpty()){
				 continue;
			 }
			 datalist.add(data);
		 }
		 int j = 0;
//		 for (Map<String,String> li : datalist) {
//			 System.out.println(j++ + "-->"+JSONObject.toJSONString(li));
//		 }
//		 System.out.println(JSONArray.toJSONString(datalist));
	 }
		 managecontractlist.forEach(manager ->{
			 tfContractManagementService.save(manager);
		 });
		 contractlist.forEach(contract ->{
		 	contract.setTfcInclude("0");//导入合同状态
			 tfContractService.save(contract);
		 });
		 booklist.forEach(contractbook ->{
			 tfStandingBookService.save(contractbook);
		 });
		 return Result.ok();
	 }

	 private Map<String, String> reversal(Map<String, String> map) {
		 Map<String, String> result = new HashMap<>();
	 	Set<String> set = map.keySet();
		 for (String key: set) {
			 result.put(map.get(key),key);
		 }
	 	return result;
	 }
	private static String getNumYear(String num){
	 	return num.split("-")[2];
	}

	 private static String getKeyValue(Cell cell) {
		 if(cell == null) {
			 return null;
		 }
		 Object obj = null;

		 switch (cell.getCellType()) {
			 case Cell.CELL_TYPE_STRING:
				 obj = cell.getStringCellValue();
//				 if(obj.toString().contains("年") && obj.toString().length() < 10){
//					 try {
//						 obj = DateUtils.parseStringToDate(obj.toString());
//					 } catch (ParseException e) {
//						 obj = cell.getStringCellValue();
//					 }
//				 }
				 break;
			 case Cell.CELL_TYPE_BOOLEAN:
				 obj = cell.getBooleanCellValue();
				 break;
			 case Cell.CELL_TYPE_NUMERIC://时间,日期,数字
				 if(DateUtil.isCellDateFormatted(cell)) {//日期类型
					 obj = cell.getDateCellValue();
					 break;
				 }
				 if(cell.getCellStyle().getDataFormatString().indexOf("%") != -1) {
					 obj = cell.getNumericCellValue()*100+"%";
					 break;
				 }
			 case Cell.CELL_TYPE_FORMULA:
				 try {
					 obj = String.valueOf(cell.getNumericCellValue());
				 } catch (IllegalStateException e) {
					 obj = String.valueOf(cell.getRichStringCellValue());
				 }
				 break;
		 }
		 if(obj != null) {
			 if(isFloat(obj)){
				 BigDecimal bd1 = new BigDecimal(obj.toString());
				 obj = bd1.toPlainString();
			 }
			 if(obj.toString().contains(".0%")) {
				 obj = obj.toString().replace(".0%","%");
			 }
		 }
		 return obj == null ? null : obj.toString().trim();
	 }

	 private static boolean isFloat(Object obj) {
	 	try{
			Float.parseFloat(obj.toString());
		}catch (Exception e){
	 		return false;
		}
	 	return  true;
	 }

	 private static Map<String,String> usermap = new HashMap<>();
	 private static Map<String,String> companymap = new HashMap<>();
	 private static Map<String,String> projectmap = new HashMap<>();
	 private static Map<String,String> invoicecode = new HashMap<>();
	 private static Map<String,String> contracttype = new HashMap<>();
	 private static Map<String,String> partbmap = new HashMap<>();

	 public static void getMap(Class clazz, Object obj,Map<String,Object> dataMap){
	 	if(dataMap == null){
	 		return;
		}
		 Field[]  fields = PoiPublicUtil.getClassFields(clazz);
		 ReflectHelper reflectHelper = new ReflectHelper(obj);
		 for (Field field: fields ) {
		 	ApiModelProperty pro = field.getAnnotation(ApiModelProperty.class);
			 if(pro == null){
			 	continue;
			 }
			 String fieldname = pro.value();
			 if(StringUtil.isEmpty(fieldname)){
			 	continue;
			 }
			 try {
				 Object val = dataMap.get(fieldname);
			 	if(!StringUtil.isNotEmpty(val)){
			 		continue;
				}
			 	if(fieldname.equals("发票类型")){
					val = invoicecode.get(val);
				}
				 if(fieldname.equals("合同分类")){
					 val = contracttype.get(val);
				 }
				 if(fieldname.equals("公司名称")){
					 val = companymap.get(val);
				 }
				 if(fieldname.equals("项目名称")){
					 val = projectmap.get(val);
				 }
				 if(fieldname.equals("乙方单位")) {
					 val = partbmap.get(val);
				 }
				 if(fieldname.equals("创建人")) {
					 val = usermap.get(val);
				 }
				 reflectHelper.setMethodValue(field.getName(),val);
			 }catch (Exception e){
			 	continue;
			 }
		 }
		 System.out.println(JSONObject.toJSONString(obj,true));
	 }



	@AutoLog(value = "查询合同验收单")
	@ApiOperation(value="查询合同验收单", notes="查询合同验收单")
	@GetMapping(value = "/acceptanceSheet")
	public Result<?> acceptanceSheet(@RequestParam(name="contractnum",required=true) String contractnum) {
		List<TfReimbursement> Rlist = financeService.getRByContractNum(contractnum);
		String acepptanceshet = null;
		for (TfReimbursement tf : Rlist) {
			if(tf.getFlowstatus().equals(Constants.FLOWABLE_PASS)
				&& StringUtil.isNotEmpty(tf.getTfrContractno())
					&& StringUtil.isNotEmpty(tf.getTfrAcceptanceform())){
					acepptanceshet = tf.getTfrAcceptanceform();
					break;
			}
		}
		if(StringUtil.isNotEmpty(acepptanceshet)){
			String urls = financeService.queryattachement(acepptanceshet);
			if(StringUtil.isNotEmpty(urls)){
				return Result.ok((Object)urls);
			}else{
				return Result.error("验收单丢失,请联系管理员!");
			}
		}else{
			return Result.error("未上传验收单!");
		}
	}
 }
