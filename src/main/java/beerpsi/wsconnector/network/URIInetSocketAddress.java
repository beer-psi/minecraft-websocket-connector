package beerpsi.wsconnector.network;

import java.net.InetSocketAddress;
import java.net.URI;

public class URIInetSocketAddress extends InetSocketAddress implements IGetURI {
    private final URI uri;

    @Override
    public URI wsconnection$getURI() {
        return uri;
    }

    public URIInetSocketAddress(InetSocketAddress addr, URI uri) {
        super(addr.getAddress(), addr.getPort());
        this.uri = uri;
    }
}
