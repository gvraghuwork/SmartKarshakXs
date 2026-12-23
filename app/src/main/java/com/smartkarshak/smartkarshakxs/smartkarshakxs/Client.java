package com.smartkarshak.smartkarshakxs.smartkarshakxs;

import android.os.AsyncTask;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;

public class Client extends AsyncTask<Void, Void, Void> {

	String dstAddress;
	int dstPort;
	String response = "";
	String reqString;
	String destType = "";
	public TaskDelegate delegate;

	Client(String addr, int port, String Req,TaskDelegate delegate) {
		dstAddress = addr;
		dstPort = port;
		reqString = Req;
		this.delegate = delegate;
	}
	Client(String addr, int port, String Req,TaskDelegate delegate, String desttype) {
		dstAddress = addr;
		dstPort = port;
		reqString = Req;
		destType = desttype;
		this.delegate = delegate;
	}
	@Override
	protected Void doInBackground(Void... arg0) {

		Socket socket = null;
		InetAddress[] desttmp;
		int numofAddr,retrycnt=0,cnttemp;
		boolean gotIPV6Adress=false;
		try {
			if(destType.equals("Local"))
				socket = new Socket(dstAddress,dstPort);
			else {
				while(true)		//in this loop it tries IPV6 address till it gets or number of retry
				{				//counts expires.  if it dont get IPV6 it exits further actions.
					desttmp = Inet6Address.getAllByName(dstAddress);
					numofAddr = desttmp.length;
					 for(cnttemp = 0;cnttemp<numofAddr;cnttemp++)
					 {
						 if(desttmp[cnttemp] instanceof Inet6Address)
						 {
							gotIPV6Adress =true;
					 		break;
						 }
					 }
					 if((retrycnt++>10)||(gotIPV6Adress))
					 	break;
				}
				if(gotIPV6Adress) {
					Inet6Address dest = (Inet6Address)desttmp[cnttemp];
					socket = new Socket(dest, dstPort);
				}
			}
			if(socket!=null)
			{

				ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(
						1024);
				byte[] buffer = new byte[1024];

				int bytesRead;
				OutputStream outputStream = socket.getOutputStream();
				InputStream inputStream = socket.getInputStream();

				outputStream.write(reqString.getBytes());

			/*
			 * notice: inputStream.read() will block if no data return
			 */
				while ((bytesRead = inputStream.read(buffer)) == -1);
				response = new String(buffer);

			}
			else
			{
				response = "Network Error";
			}

		} catch (UnknownHostException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			response = "UnknownHostException: " + e.toString();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			response = "IOException: " + e.toString();
		}
		catch (Exception e)
		{
			response = "Network Error";
		}
		finally {
			if (socket != null) {
				try {
					socket.close();
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}
		return null;
	}

	@Override
	protected void onPostExecute(Void result) {
		super.onPostExecute(result);
		delegate.OnStatusUpdate(response);
	}

}
