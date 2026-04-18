# MultiJoin

[English](README-en.md)

MultiJoin 是一个 Velocity 插件，用于把玩家在代理服上的身份与外部 MultiJoin 服务进行绑定。插件提供玩家命令，从外部接口获取绑定 token，并把玩家的 Velocity UUID 或已有 MultiJoin profile 信息提交给绑定服务。

## 作用

- 为玩家生成绑定 token，方便在其它平台或服务中完成账号关联。
- 将当前玩家身份与指定 token 绑定。
- 根据玩家 GameProfile 中的 `multijoin` 数据解除绑定。
- 通过 Velocity 权限系统控制绑定和解绑命令的使用。

## 安装

1. 下载插件 jar。
2. 将 jar 放入 Velocity 的 `plugins` 目录。
3. 启动一次 Velocity，让插件生成默认配置文件。
4. 编辑插件数据目录中的 `config.properties`。
5. 重启 Velocity 或重新加载代理服。

默认配置：

```properties
api=http://127.0.0.1:2268/bind
key=
```

`api` 应指向 MultiJoin 绑定服务接口，`key` 应填写服务端约定的访问密钥。

## 命令

插件注册主命令 `multijoin`，并同时以 `mj` 作为命令别名注册到 Velocity。

```text
/mj bind
/mj bind <token>
/mj unbind
```

`/mj bind` 不带参数时会向 API 请求 token，并在聊天栏返回可点击复制的 token。`/mj bind <token>` 会把当前玩家与 token 绑定。`/mj unbind` 会解除当前玩家已有的 MultiJoin 绑定。

## 权限

```text
multijoin.bind
multijoin.unbind
```

玩家需要拥有对应权限才能执行绑定或解绑命令。

## 注意事项

- 本插件面向 Velocity 代理端，不是 Bukkit、Spigot 或 Paper 服务端插件。
- `api` 和 `key` 不能为空，否则命令会直接失败。
- 当前请求参数直接拼接到 URL 中，建议 token、key 和 API 地址只使用 URL 安全字符。
- 绑定接口需要按插件预期返回状态码：获取 token 成功返回 `200`，绑定和解绑成功返回 `204`。
- 解绑依赖玩家 GameProfile 中的 `multijoin` 属性；如果玩家没有该数据，解绑会失败。

## 许可证

本项目使用 [MIT License](LICENSE) 开源。
