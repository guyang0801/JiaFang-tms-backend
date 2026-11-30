package cn.iocoder.yudao.module.system.service.user;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountRespVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountSaveReqVO;

import java.util.List;

/**
 * 承运商账号专用 Service：只处理 account_type=2，业务动作全部委托原生用户/权限服务。
 */
public interface CarrierAccountService {

    Long createCarrierAccount(CarrierAccountSaveReqVO reqVO);

    void updateCarrierAccount(CarrierAccountSaveReqVO reqVO);

    void deleteCarrierAccount(Long id);

    /** 整批原子：任一账号校验失败则整批拒绝，不部分删除 */
    void deleteCarrierAccountList(List<Long> ids);

    void updateCarrierAccountStatus(Long id, Integer status);

    void resetCarrierAccountPassword(Long id);

    CarrierAccountRespVO getCarrierAccount(Long id);

    PageResult<CarrierAccountRespVO> getCarrierAccountPage(CarrierAccountPageReqVO reqVO);

}
