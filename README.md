# MultiJoin

[English](README-en.md)

这是 [MultiJoin](https://github.com/Dainsleif233/MultiJoin) 的 Velocity 配套插件，不是独立的登录聚合服务。

[MultiJoin](https://github.com/Dainsleif233/MultiJoin) 负责聚合多个 Yggdrasil `hasJoined` 入口、维护 `multijoin` 元数据，并提供绑定 API。本仓库只负责把这些能力接到 Velocity：给玩家提供绑定命令，并把请求转发到 MultiJoin 的 `/bind` 接口。

## 这个仓库负责什么

- 为玩家申请绑定 token。
- 让玩家在游戏内执行绑定和解绑。
- 读取玩家 `GameProfile` 里的 `multijoin` 数据，配合 MultiJoin 完成解绑。
- 用 Velocity 权限节点控制谁能使用这些命令。

如果你要部署的是 MultiJoin 本体，而不是 Velocity 侧命令插件，请直接去上面的 MultiJoin 仓库，不要只装这个仓库里的 jar。

## 依赖关系

使用这个插件之前，需要先把 MultiJoin 跑起来，并确保 Velocity 能访问它的绑定接口。

默认情况下，这个插件会请求：

```properties
http://127.0.0.1:2268/bind
```

也就是说：

- MultiJoin 需要先启动。
- MultiJoin 和这个插件必须使用同一套绑定密钥。
- 如果 MultiJoin 不在本机，就把配置里的 `127.0.0.1` 改成实际地址。

## 安装

1. 构建或下载本项目的 jar。
2. 放进 Velocity 的 `plugins` 目录。
3. 启动一次 Velocity，让插件生成配置文件。
4. 编辑插件数据目录中的 `config.properties`。
5. 重启 Velocity。

默认配置如下：

```properties
api=http://127.0.0.1:2268/bind
key=
```

字段说明：

- `api`：MultiJoin 暴露出来的绑定接口地址。
- `key`：必须与 MultiJoin `config.toml` 中配置的绑定密钥一致。

## 命令

```text
/mj bind
/mj bind <token>
/mj unbind
```

- `/mj bind`：向 MultiJoin 申请一个绑定 token，并在聊天栏返回可点击复制的结果。
- `/mj bind <token>`：把当前玩家和这个 token 对应的目标 profile 绑定起来。
- `/mj unbind`：解除当前玩家已有的 MultiJoin 绑定。

## 权限

```text
multijoin.bind
multijoin.unbind
```

## 使用前提

- 这是 Velocity 插件，不适用于 Bukkit、Spigot 或 Paper 后端。
- MultiJoin 需要已经正确配置并运行，否则这里的命令只会请求失败。
- `api` 和 `key` 不能为空。
- 解绑依赖玩家 `GameProfile` 中已有 `multijoin` 属性；没有这份数据时，插件无法替你推断解绑目标。
- 当前请求参数直接拼到 URL 上，`api`、`key`、`token` 最好只使用 URL 安全字符。

## 许可证

本项目使用 [MIT License](LICENSE) 开源。
