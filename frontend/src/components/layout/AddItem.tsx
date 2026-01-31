import React, {useState} from 'react';
import {Modal, Button, Form} from 'react-bootstrap';
import type {MenuItem} from '../../types/MenuItem';

/* Add a new menu item */
interface Props {
    onAdd: (item: Omit<MenuItem, 'id'>) => void;
}

const AddItem: React.FC<Props> = ({onAdd}) => {
    const [show, setShow] = useState(false);
    const [name, setName] = useState('');
    const [price, setPrice] = useState('');
    const [description, setDescription] = useState('');

    const handleClose = () => {
        setName('');
        setPrice('');
        setDescription('');
        setShow(false);
    };

    const handleSave = () => {
        if (!name.trim() || !price) return;
        onAdd({name: name.trim(), price: Number(price),description: description.trim(), available: true});
        handleClose();
    };

    return (<>
            <button className="btn btn-primary add-item-btn" onClick={() => setShow(true)}>
                Add Item
            </button>

            {/* Modal for adding a new menu item */}
            <Modal show={show} onHide={handleClose} centered>
                <Modal.Header closeButton>
                    <Modal.Title>Add Menu Item</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        {/* Name input */}
                        <Form.Group className="mb-3">
                            <Form.Label>Name</Form.Label>
                            <Form.Control
                                value={name}
                                onChange={(e) => setName(e.target.value)}
                                placeholder="e.g. Food Name"
                            />
                        </Form.Group>
                        {/* Description input */}
                        <Form.Group className="mb-3">
                            <Form.Label>Description</Form.Label>
                            <Form.Control
                                as="textarea"
                                rows={3}
                                value={description}
                                onChange={(e) => setDescription(e.target.value)}
                                placeholder="e.g. Description of ingredients"
                            />
                        </Form.Group>
                        {/* Price input */}
                        <Form.Group className="mb-3">
                            <Form.Label>Price (£)</Form.Label>
                            <Form.Control
                                type="number"
                                step="0.01"
                                value={price}
                                onChange={(e) => setPrice(e.target.value)}
                                placeholder="e.g. 8.50"
                            />
                        </Form.Group>
                    </Form>
                </Modal.Body>
                {/* Modal actions: Add item or Don't Add */}
                <Modal.Footer>
                    <Button variant="secondary" onClick={handleClose}>
                        Cancel
                    </Button>
                    <Button variant="primary" onClick={handleSave}>
                        Add
                    </Button>
                </Modal.Footer>
            </Modal>
        </>);
};

export default AddItem;