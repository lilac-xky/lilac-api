declare namespace API {
  type ApiKeyVO = {
    /** 主键 */
    id?: number;
    /** 调用方公钥 */
    accessKey?: string;
    /** 调用方私钥，列表场景下已脱敏，仅生成时返回明文 */
    secreKey?: string;
    /** 创建时间 */
    createTime?: string;
    /** 更新时间 */
    updateTime?: string;
  };

  type DeleteRequest = {
    /** id */
    id?: number;
  };

  type getInterfaceInfoByIdParams = {
    /** 接口信息ID */
    id?: number;
  };

  type getMarketDetailParams = {
    /** 接口信息ID */
    id?: number;
  };

  type IdRequest = {
    /** id */
    id?: number;
  };

  type InterfaceInfo = {
    /** 主键 */
    id?: number;
    /** 名称 */
    name?: string;
    /** 描述 */
    description?: string;
    /** 接口地址 */
    url?: string;
    /** 请求参数 */
    requestParams?: string;
    /** 请求头 */
    requestHeader?: string;
    /** 响应头 */
    responseHeader?: string;
    /** 接口状态（0-关闭，1-开启） */
    status?: number;
    /** 请求类型 */
    method?: string;
    /** 创建人 */
    userId?: number;
    /** 创建时间 */
    createTime?: string;
    /** 更新时间 */
    updateTime?: string;
    /** 是否删除(0-未删, 1-已删) */
    isDeleted?: number;
  };

  type InterfaceInfoAddRequest = {
    /** 名称 */
    name?: string;
    /** 描述 */
    description?: string;
    /** 接口地址 */
    url?: string;
    /** 请求参数 */
    requestParams?: string;
    /** 请求头 */
    requestHeader?: string;
    /** 响应头 */
    responseHeader?: string;
    /** 请求类型 */
    method?: string;
  };

  type InterfaceInfoQueryRequest = {
    /** 当前页 */
    current?: number;
    /** 页面大小 */
    pageSize?: number;
    /** 排序顺序（默认：升序） */
    sortOrder?: string;
    /** 排序字段 */
    sortField?: string;
    /** 主键 */
    id?: number;
    /** 名称 */
    name?: string;
    /** 描述 */
    description?: string;
    /** 接口地址 */
    url?: string;
    /** 请求参数 */
    requestParams?: string;
    /** 请求头 */
    requestHeader?: string;
    /** 响应头 */
    responseHeader?: string;
    /** 接口状态（0-关闭，1-开启） */
    status?: number;
    /** 请求类型 */
    method?: string;
    /** 创建人 */
    userId?: number;
  };

  type InterfaceInfoUpdateRequest = {
    /** 主键 */
    id?: number;
    /** 名称 */
    name?: string;
    /** 描述 */
    description?: string;
    /** 接口地址 */
    url?: string;
    /** 请求参数 */
    requestParams?: string;
    /** 请求头 */
    requestHeader?: string;
    /** 响应头 */
    responseHeader?: string;
    /** 接口状态（0-关闭，1-开启） */
    status?: number;
    /** 请求类型 */
    method?: string;
  };

  type InterfaceMarketVO = {
    /** 主键 */
    id?: number;
    /** 名称 */
    name?: string;
    /** 描述 */
    description?: string;
    /** 接口地址 */
    url?: string;
    /** 请求类型 */
    method?: string;
    /** 请求参数 */
    requestParams?: string;
    /** 请求头 */
    requestHeader?: string;
    /** 响应头 */
    responseHeader?: string;
  };

  type InvokeInterfaceRequest = {
    /** 主键 */
    id?: number;
    /** 请求参数 */
    requestParams?: string;
  };

  type listInterfaceInfoByPageParams = {
    /** 当前页 */
    current?: number;
    /** 页面大小 */
    pageSize?: number;
    /** 排序顺序（默认：升序） */
    sortOrder?: string;
    /** 排序字段 */
    sortField?: string;
    /** 主键 */
    id?: number;
    /** 名称 */
    name?: string;
    /** 描述 */
    description?: string;
    /** 接口地址 */
    url?: string;
    /** 请求参数 */
    requestParams?: string;
    /** 请求头 */
    requestHeader?: string;
    /** 响应头 */
    responseHeader?: string;
    /** 接口状态（0-关闭，1-开启） */
    status?: number;
    /** 请求类型 */
    method?: string;
    /** 创建人 */
    userId?: number;
  };

  type listInterfaceInfoParams = {
    /** 当前页 */
    current?: number;
    /** 页面大小 */
    pageSize?: number;
    /** 排序顺序（默认：升序） */
    sortOrder?: string;
    /** 排序字段 */
    sortField?: string;
    /** 主键 */
    id?: number;
    /** 名称 */
    name?: string;
    /** 描述 */
    description?: string;
    /** 接口地址 */
    url?: string;
    /** 请求参数 */
    requestParams?: string;
    /** 请求头 */
    requestHeader?: string;
    /** 响应头 */
    responseHeader?: string;
    /** 接口状态（0-关闭，1-开启） */
    status?: number;
    /** 请求类型 */
    method?: string;
    /** 创建人 */
    userId?: number;
  };

  type LoginUserVO = {
    id?: number;
    /** 用户名 */
    userAccount?: string;
    /** 邮箱 */
    email?: string;
    /** 昵称 */
    username?: string;
    /** 头像 */
    avatar?: string;
    /** 角色(admin管理,user普通用户) */
    role?: string;
    /** 1正常，0异常 */
    status?: number;
    /** token */
    token?: string;
  };

  type OrderItem = {
    column?: string;
    asc?: boolean;
  };

  type PageInterfaceInfo = {
    records?: InterfaceInfo[];
    total?: number;
    size?: number;
    current?: number;
    orders?: OrderItem[];
    optimizeCountSql?: boolean;
    searchCount?: boolean;
    optimizeJoinOfCountSql?: boolean;
    maxLimit?: number;
    countId?: string;
  };

  type PageInterfaceMarketVO = {
    records?: InterfaceMarketVO[];
    total?: number;
    size?: number;
    current?: number;
    orders?: OrderItem[];
    optimizeCountSql?: boolean;
    searchCount?: boolean;
    optimizeJoinOfCountSql?: boolean;
    maxLimit?: number;
    countId?: string;
  };

  type PageUserVO = {
    records?: UserVO[];
    total?: number;
    size?: number;
    current?: number;
    orders?: OrderItem[];
    optimizeCountSql?: boolean;
    searchCount?: boolean;
    optimizeJoinOfCountSql?: boolean;
    maxLimit?: number;
    countId?: string;
  };

  type ResultApiKeyVO = {
    code?: number;
    msg?: string;
    data?: ApiKeyVO;
  };

  type ResultBoolean = {
    code?: number;
    msg?: string;
    data?: boolean;
  };

  type ResultInterfaceInfo = {
    code?: number;
    msg?: string;
    data?: InterfaceInfo;
  };

  type ResultInterfaceMarketVO = {
    code?: number;
    msg?: string;
    data?: InterfaceMarketVO;
  };

  type ResultListApiKeyVO = {
    code?: number;
    msg?: string;
    data?: ApiKeyVO[];
  };

  type ResultListInterfaceInfo = {
    code?: number;
    msg?: string;
    data?: InterfaceInfo[];
  };

  type ResultLoginUserVO = {
    code?: number;
    msg?: string;
    data?: LoginUserVO;
  };

  type ResultLong = {
    code?: number;
    msg?: string;
    data?: number;
  };

  type ResultObject = {
    code?: number;
    msg?: string;
    data?: string;
  };

  type ResultPageInterfaceInfo = {
    code?: number;
    msg?: string;
    data?: PageInterfaceInfo;
  };

  type ResultPageInterfaceMarketVO = {
    code?: number;
    msg?: string;
    data?: PageInterfaceMarketVO;
  };

  type ResultPageUserVO = {
    code?: number;
    msg?: string;
    data?: PageUserVO;
  };

  type sendRegisterCodeParams = {
    /** 邮箱 */
    email: string;
  };

  type UserEditRequest = {
    /** id */
    id?: number;
    /** 用户名 */
    userAccount?: string;
    /** 邮箱 */
    email?: string;
    /** 昵称 */
    username?: string;
    /** 头像 */
    avatar?: string;
    /** 角色(admin管理,user普通用户) */
    role?: string;
    /** 1正常，0异常 */
    status?: number;
  };

  type UserLoginRequest = {
    /** 账号 */
    account?: string;
    /** 密码 */
    password?: string;
  };

  type UserQueryRequest = {
    /** 当前页 */
    current?: number;
    /** 页面大小 */
    pageSize?: number;
    /** 排序顺序（默认：升序） */
    sortOrder?: string;
    /** 排序字段 */
    sortField?: string;
    /** id */
    id?: number;
    /** 用户名 */
    userAccount?: string;
    /** 邮箱 */
    email?: string;
    /** 昵称 */
    username?: string;
    /** 角色(admin管理,user普通用户) */
    role?: string;
    /** 1正常，0异常 */
    status?: number;
  };

  type UserRegisterRequest = {
    /** 账号 */
    userAccount?: string;
    /** 邮箱 */
    email?: string;
    /** 密码 */
    password?: string;
    /** 确认密码 */
    checkPassword?: string;
    /** 验证码 */
    code?: string;
  };

  type UserStatusRequest = {
    id?: number;
    /** 1正常，0异常 */
    status?: number;
  };

  type UserUpdateRequest = {
    /** id */
    id?: number;
    /** 用户名 */
    userAccount?: string;
    /** 邮箱 */
    email?: string;
    /** 昵称 */
    username?: string;
    /** 头像 */
    avatar?: string;
    /** 角色(admin管理,user普通用户) */
    role?: string;
    /** 1正常，0异常 */
    status?: number;
  };

  type UserVO = {
    id?: number;
    /** 用户名 */
    userAccount?: string;
    /** 邮箱 */
    email?: string;
    /** 昵称 */
    username?: string;
    /** 头像 */
    avatar?: string;
    /** 角色(admin管理,user普通用户) */
    role?: string;
    /** 1正常，0异常 */
    status?: number;
    /** 创建时间 */
    createTime?: string;
  };

  type UserInterfaceInfo = {
    /** 主键 */
    id?: number;
    /** 调用用户Id */
    userId?: number;
    /** 接口Id */
    interfaceInfoId?: number;
    /** 总调用次数 */
    totalNum?: number;
    /** 剩余调用次数 */
    leftNum?: number;
    /** 0-正常，1-禁用 */
    status?: number;
    /** 创建时间 */
    createTime?: string;
    /** 更新时间 */
    updateTime?: string;
  };

  type UserInterfaceInfoVO = {
    /** 主键 */
    id?: number;
    /** 调用用户Id */
    userId?: number;
    /** 接口Id */
    interfaceInfoId?: number;
    /** 总调用次数 */
    totalNum?: number;
    /** 剩余调用次数 */
    leftNum?: number;
    /** 0-正常，1-禁用 */
    status?: number;
    /** 创建时间 */
    createTime?: string;
    /** 更新时间 */
    updateTime?: string;
    /** 用户账号 */
    userAccount?: string;
    /** 用户昵称 */
    username?: string;
    /** 接口名称 */
    interfaceName?: string;
    /** 接口地址 */
    interfaceUrl?: string;
    /** 请求方式 */
    interfaceMethod?: string;
    /** 接口状态（0-下线，1-上线） */
    interfaceStatus?: number;
  };

  type UserInterfaceInfoAddRequest = {
    /** 用户 Id（管理端可指定，普通新增时由后端写入登录用户） */
    userId?: number;
    /** 接口 Id */
    interfaceInfoId?: number;
    /** 总调用次数 */
    totalNum?: number;
    /** 剩余调用次数 */
    leftNum?: number;
  };

  type UserInterfaceInfoUpdateRequest = {
    /** 主键 */
    id?: number;
    /** 接口 Id */
    interfaceInfoId?: number;
    /** 总调用次数 */
    totalNum?: number;
    /** 剩余调用次数 */
    leftNum?: number;
    /** 0-正常，1-禁用 */
    status?: number;
  };

  type UserInterfaceInfoQueryRequest = {
    /** 当前页 */
    current?: number;
    /** 页面大小 */
    pageSize?: number;
    /** 排序顺序（默认：升序） */
    sortOrder?: string;
    /** 排序字段 */
    sortField?: string;
    /** 主键 */
    id?: number;
    /** 调用用户Id */
    userId?: number;
    /** 接口Id */
    interfaceInfoId?: number;
    /** 总调用次数 */
    totalNum?: number;
    /** 剩余调用次数 */
    leftNum?: number;
    /** 0-正常，1-禁用 */
    status?: number;
    /** 用户关键字（模糊匹配 userAccount / username） */
    userKeyword?: string;
    /** 接口关键字（模糊匹配 name / url） */
    interfaceKeyword?: string;
  };

  type PageUserInterfaceInfoVO = {
    records?: UserInterfaceInfoVO[];
    total?: number;
    size?: number;
    current?: number;
    orders?: OrderItem[];
    optimizeCountSql?: boolean;
    searchCount?: boolean;
    optimizeJoinOfCountSql?: boolean;
    maxLimit?: number;
    countId?: string;
  };

  type ResultUserInterfaceInfo = {
    code?: number;
    msg?: string;
    data?: UserInterfaceInfo;
  };

  type ResultPageUserInterfaceInfoVO = {
    code?: number;
    msg?: string;
    data?: PageUserInterfaceInfoVO;
  };

  type ResultListUserInterfaceInfoVO = {
    code?: number;
    msg?: string;
    data?: UserInterfaceInfoVO[];
  };
}
