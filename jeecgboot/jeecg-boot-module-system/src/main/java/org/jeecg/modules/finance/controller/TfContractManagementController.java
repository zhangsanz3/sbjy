package org.jeecg.modules.finance.controller;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.ReflectHelper;
import org.jeecg.modules.finance.entity.TfApply;
import org.jeecg.modules.finance.entity.TfContract;
import org.jeecg.modules.finance.entity.TfContractManagement;
import org.jeecg.modules.finance.entity.TfStandingBook;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.finance.service.ITfContractManagementService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.finance.service.ITfContractService;
import org.jeecg.modules.finance.service.ITfStandingBookService;
import org.jeecg.modules.system.util.StringUtil;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecgframework.poi.util.ExcelUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;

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
	@PermissionData(pageComponent = "finance/TfContractManagement")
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
	 * @param tfContractManagement
	 * @return
	 */
	@AutoLog(value = "合同管理-添加")
	@ApiOperation(value="合同管理-添加", notes="合同管理-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfContractManagement tfContractManagement) {
		String num =  financeService.getprojectCode(tfContractManagement.getProjectname())
				+ "-" + tfContractManagement.getTfcmType()
				+ "-" + DateUtils.getYear() + "-" + StringUtil.getNum(tfContractManagementService.count(getnumwapper(tfContractManagement.getCompany()))+"");
		tfContractManagement.setTfcmNum(num);
		//生成合同台账编号
		addContractBook(tfContractManagement);
		tfContractManagementService.save(tfContractManagement);
		return Result.ok("添加成功！");
	}
	 private QueryWrapper getnumwapper(String company){
		 QueryWrapper<TfContractManagement> wapper = new QueryWrapper<>();
		 wapper.eq("company",company);
		 return wapper;
	 }
	 /**
	  * 生成合同台账编号
	  * @param tfContractManagement
	  */
	 private void addContractBook(TfContractManagement tfContractManagement) {
		 TfStandingBook book = new TfStandingBook();
		 book.setTfsbCnum(tfContractManagement.getTfcmNum());
		 tfStandingBookService.save(book);
	 }
//	 公司+项目+JA+年份+编号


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
      * @param tfContractManagement
      * @return
      */
	@AutoLog(value = "合同管理-编辑")
	@ApiOperation(value="合同管理-编辑", notes="合同管理-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfContractManagement tfContractManagement) {
		tfContractManagementService.updateById(tfContractManagement);
		return Result.ok("编辑成功!");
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
		tfContractManagementService.removeById(id);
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
		this.tfContractManagementService.removeByIds(Arrays.asList(ids.split(",")));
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
        return super.exportXls(request, tfContractManagement, TfContractManagement.class, "合同管理");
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
        return super.importExcel(request, response, TfContractManagement.class);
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
		 String filename = part.getName();
		 Workbook book = new XSSFWorkbook(part.getInputStream());
		 Sheet sheet = book.getSheetAt(0);
		 int rowsize = sheet.getLastRowNum();
		 Map<Integer,String> titlemap = new HashMap<>();
		 List<Map<String,String>> datalist = new ArrayList<>();
		 for (int i = 0; i < rowsize; i++) {
			Row row = sheet.getRow(i);
			Map<String,String> data = new HashMap<>();
			 for (int j = 0; j < row.getLastCellNum(); j++) {
				 Cell cell = row.getCell(j);
				 String cellval = getKeyValue(cell);
				 if(i ==0){
				 	if(cellval == null){
				 		continue;
					}
				 	if(cellval.equals("已付款")){
						cellval = "已付金额";
					}
					 if(cellval.equals("未付款")){
						 cellval = "未付金额";
					 }
					 titlemap.put(j,cellval);
				 	continue;
				 }
				 data.put(titlemap.get(j),cellval);
			 }
			 //生成管理合同数据
			 TfContractManagement manager = new TfContractManagement();
			 getMap(TfContractManagement.class,manager,data);
//			 tfContractManagementService.save(manager);
			 //生成合同数据
			 TfContract contract = new TfContract();
			 getMap(TfContract.class,contract,data);
//			 tfContractService.save(contract);
			 //生成合同台账数据
			 TfStandingBook contractbook = new TfStandingBook();
			 getMap(TfStandingBook.class,contractbook,data);
//			 tfStandingBookService.save(contractbook);
			 datalist.add(data);
		 }
		 System.out.printf(JSONArray.toJSONString(datalist));

		 return Result.ok();
	 }
	 private static String getKeyValue(Cell cell) {
		 Object obj = null;
		 switch (cell.getCellType()) {
			 case Cell.CELL_TYPE_STRING:
				 obj = cell.getStringCellValue();
				 break;
			 case Cell.CELL_TYPE_BOOLEAN:
				 obj = cell.getBooleanCellValue();
				 break;
			 case Cell.CELL_TYPE_NUMERIC:
				 obj = cell.getNumericCellValue();
				 break;
			 case Cell.CELL_TYPE_FORMULA:
				 try {
					 obj = String.valueOf(cell.getNumericCellValue());
					 System.out.printf(obj.toString());
				 } catch (IllegalStateException e) {
					 obj = String.valueOf(cell.getRichStringCellValue());
					 System.out.printf(obj.toString());
				 }
//				 obj = cell.getCellFormula();
				 break;
		 }
		 return obj == null ? null : obj.toString().trim();
	 }

	 public void getMap(Class clazz, Object obj,Map<String,String> dataMap){
		 Field[]  fields = clazz.getFields();
		 ReflectHelper reflectHelper = new ReflectHelper(obj);
		 for (Field field: fields ) {
			 ApiModelProperty pro = field.getAnnotation(ApiModelProperty.class);
			 String fieldname = pro.value();
			 if(StringUtil.isEmpty(fieldname)){
			 	continue;
			 }
			 try {
				 reflectHelper.setMethodValue(fieldname,dataMap.get(fieldname));
			 }catch (Exception e){
			 	continue;
			 }

		 }
	 }

}
