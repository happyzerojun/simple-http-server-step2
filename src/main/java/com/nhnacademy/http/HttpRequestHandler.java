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
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Slf4j
/* TODO#6 Java에서 Thread는 implements Runnable or extends Thread를 이용해서 Thread를 만들 수 있습니다.
*  implements Runnable을 사용하여 구현 합니다.
*/

public class HttpRequestHandler implements Runnable {
    private final Socket client;

    private final static String CRLF="\r\n";

    public HttpRequestHandler(Socket client) {
        //TODO#7 생성자를 초기화 합니다., cleint null or socket close 되었다면 적절히 Exception을 발생시킵니다.
        if (Objects.isNull(client) || client.isClosed()) {
            throw new IllegalArgumentException("client socket is null or closed");
        }
        this.client = client;
    }


    public void run() {
        //TODO#8 exercise-simple-http-server-step1을 참고 하여 구현 합니다.
        try (
            Socket socket = this.client;
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
        ) {

            StringBuilder requestBuilder = new StringBuilder();
            log.debug("------HTTP-REQUEST_start()");
            while (true) {
                String line = bufferedReader.readLine();
                //TODO#7  requestBuilder에 append 합니다.
                requestBuilder.append(line);

                log.debug("{}", line);

                //TODO#8 종료 조건 null or size==0
                if (Objects.isNull(line) || line.length() == 0)
                    break;
            }
            log.debug("------HTTP-REQUEST_end()");

            //TODO#9 clinet에 응답할 html을 작성합니다.
            /*
                <html>
                    <body>
                        <h1>hello java</h1>
                    </body>
                </html>
            */


            StringBuilder responseBody = new StringBuilder();
            responseBody.append("<html>");
            //html tag를 추가하세요.
            responseBody.append("<body>");
            responseBody.append("<h1>hello java</h1>");
            responseBody.append("</body>");
            responseBody.append("</html>");

            StringBuilder responseHeader = new StringBuilder();

            //TODO#10 HTTP/1.0 200 OK
            responseHeader.append(String.format("HTTP/1.0 200 OK%s", CRLF));

            responseHeader.append(String.format("Server: HTTP server/0.1%s", CRLF));

            //TODO#11 Content-type: text/html; charset=UTF-8"
            responseHeader.append(String.format("Content-type: text/html; charset=%s%s", "UTF-8", CRLF));


            //TODO#12  Connection: close 헤더를 사용하면 해당 요청 후에 연결이 닫히게 된다.
            responseHeader.append(String.format("Connection: close%s", CRLF));

            //TODO#13 responseBody의  Content-Length를 설정 합니다.
            responseHeader.append(String.format("Content-Length: %d%s%s", responseBody.toString().getBytes(StandardCharsets.UTF_8).length, CRLF, CRLF));

            //TODO#14 write Response Header
            bufferedWriter.write(responseHeader.toString());

            //TODO#15 write Response Body
            bufferedWriter.write(responseBody.toString());

            //TODO#16 buffer에 등록된 Response (header, body) flush 합니다.(socket을 통해서 clent에 응답 합니다.)
            bufferedWriter.flush();

            log.debug("header:{}",responseHeader);
            log.debug("body:{}",responseBody);

        }catch (IOException e){
            log.error("socket error : {}",e);
        }
    }//end start
}
