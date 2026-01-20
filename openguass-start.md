Mac环境下配置openguass容器：
1. Docker启动容器命令：（注意是mac环境）
docker run --name library-opengauss \
 --privileged=true \
 --shm-size=1g \
 -d \
 -e GS_PASSWORD=Library@123 \
 -p 5432:5432 \
 opengauss/opengauss:3.1.0
2. 进入容器终端：
docker exec -it library-opengauss bash
3. 切换用户并使用gsql进入opengauss：
su - opengauss
gsql -d postgres -U gaussdb -W Library@123（如果没有gsql命令则使用如下命令）
find / -name gsql（使用实际查找到的路径替换下面的路径/user/local/opengauss/bin/gsal）
export LD_LIBRARY_PATH=/usr/local/opengauss/lib:$LD_LIBRARY_PATH
/usr/local/opengauss/bin/gsql -d postgres -U gaussdb -W Library@123（创建环境变量并执行）
4. 创建新数据库
CREATE DATABASE library_db;
5. 检查并退出
\l
\q
6. 使用图形化界面操作opengauss：
opengauss支持postgreSQL，因此可以使用这个驱动连接。