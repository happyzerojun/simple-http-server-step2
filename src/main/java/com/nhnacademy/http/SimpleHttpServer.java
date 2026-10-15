/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + * While every precaution has been taken in the preparation of this resource,  assumes no
 * + responsibility for errors or omissions, or for damages resulting from the use of the information
 * + contained herein
 * + No part of this resource may be reproduced, stored in a retrieval system, or transmitted, in any
 * + form or by any means, electronic, mechanical, photocopying, recording, or otherwise, without the
 * + prior written permission.
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy.http;

import lombok.extern.slf4j.Slf4j;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

@Slf4j
public class SimpleHttpServer {

    private final int port;
    private static final int DEFAULT_PORT=8080;
    private final ServerSocket serverSocket;

    public SimpleHttpServer(){
        this(DEFAULT_PORT);
    }

    public SimpleHttpServer(int port) {
        //TODO#1 - port < 0 IllegalArgumentException이 발생 합니다. 적절한 Error Message를 작성하세요
        // 음수 port는 유효하지 않으므로 서버 생성 전에 차단합니다.
        if (port < 0) {
            throw new IllegalArgumentException(String.format("port must be greater than or equal to 0 : %d", port));
        }

        //TODO#2 serverSocket을 생성합니다.
        // 지정한 port로 ServerSocket을 열어 클라이언트 연결을 받을 준비를 합니다.
        // ServerSocket 생성자는 checked exception(IOException)을 던지므로 RuntimeException으로 감싸 전달합니다.
        this.port = port;
        try {
            serverSocket = new ServerSocket(this.port);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public synchronized void start() throws IOException {
        try{
            //TODO#3 interrupt가 발생하면 application이 종료 합니다. while 조건을 수정하세요.
            // 현재 thread에 interrupt가 걸리면 루프를 빠져나와 서버가 종료됩니다.
            while(!Thread.currentThread().isInterrupted()){
                //TODO#4 - client가 연결될 때 까지 대기 합니다.
                // accept()는 클라이언트가 접속할 때까지 blocking 되고, 접속하면 통신용 Socket을 반환합니다.
                Socket client = serverSocket.accept();

                //TODO#5 - Client와 서버가 연결 되면 HttpRequestHandler를 이용해서 Thread을 생성하고 실행 합니다.
                // 요청 처리를 별도 thread에 맡겨 main 루프는 곧바로 다음 클라이언트를 accept 할 수 있습니다.
                Thread thread = new Thread(new HttpRequestHandler(client));
                thread.start();
            }
        }catch (Exception e){
            log.debug("{},",e.getMessage());
        }
    }
}
